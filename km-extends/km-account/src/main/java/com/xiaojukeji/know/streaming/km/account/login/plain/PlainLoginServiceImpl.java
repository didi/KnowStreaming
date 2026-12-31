package com.xiaojukeji.know.streaming.km.account.login.plain;

import com.didiglobal.logi.security.common.Result;
import com.didiglobal.logi.security.common.dto.account.AccountLoginDTO;
import com.didiglobal.logi.security.common.entity.user.User;
import com.didiglobal.logi.security.common.enums.ResultCode;
import com.didiglobal.logi.security.common.vo.user.UserBriefVO;
import com.didiglobal.logi.security.exception.LogiSecurityException;
import com.didiglobal.logi.security.extend.LoginExtend;
import com.didiglobal.logi.security.service.UserService;
import com.didiglobal.logi.security.util.CopyBeanUtil;
import com.didiglobal.logi.security.util.PWEncryptUtil;
import com.xiaojukeji.know.streaming.km.common.security.AccountAuthorizationService;
import com.xiaojukeji.know.streaming.km.common.security.CookieSecurityUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;

import static com.didiglobal.logi.security.util.HttpRequestUtil.COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC;
import static com.didiglobal.logi.security.util.HttpRequestUtil.REDIRECT_CODE;
import static com.didiglobal.logi.security.util.HttpRequestUtil.USER;
import static com.didiglobal.logi.security.util.HttpRequestUtil.USER_ID;

/**
 * Default account login implementation. The request must be protected by
 * HTTPS, so the password is validated directly instead of using a browser
 * visible shared AES key.
 */
@Service("plainLoginExtendImpl")
public class PlainLoginServiceImpl implements LoginExtend {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlainLoginServiceImpl.class);

    @Autowired
    private UserService userService;

    @Autowired(required = false)
    private AccountAuthorizationService accountAuthorizationService;

    @Value("${security.login.require-https:true}")
    private boolean requireHttps;

    @Override
    public UserBriefVO verifyLogin(AccountLoginDTO loginDTO,
                                   HttpServletRequest request,
                                   HttpServletResponse response) throws LogiSecurityException {
        if (requireHttps && !request.isSecure()) {
            response.setStatus(426);
            throw new LogiSecurityException(ResultCode.USER_CREDENTIALS_ERROR);
        }
        User user = userService.getUserByUserName(loginDTO.getUserName());
        if (user == null || !matchesStoredPassword(user.getPw(), loginDTO.getPw())) {
            throw new LogiSecurityException(ResultCode.USER_CREDENTIALS_ERROR);
        }
        initLoginContext(request, response, loginDTO.getUserName(), user.getId(), true);
        return CopyBeanUtil.copy(user, UserBriefVO.class);
    }

    @Override
    public Result<Boolean> logout(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.setStatus(REDIRECT_CODE);
        CookieSecurityUtil.clearCookie(request, response, USER);
        CookieSecurityUtil.clearCookie(request, response, USER_ID);
        CookieSecurityUtil.clearCookie(request, response, CookieSecurityUtil.CSRF_COOKIE_NAME);
        return Result.buildSucc(Boolean.TRUE);
    }

    @Override
    public boolean interceptorCheck(HttpServletRequest request, HttpServletResponse response,
                                    String requestMappingValue, List<String> whiteMappingValues) throws IOException {
        if (StringUtils.isEmpty(requestMappingValue)) {
            return false;
        }
        for (String mapping : whiteMappingValues) {
            if (matchesMapping(requestMappingValue, mapping)) {
                return true;
            }
        }

        String userName = getSessionUserName(request);
        if (StringUtils.isEmpty(userName)) {
            logout(request, response);
            return false;
        }
        User user = userService.getUserByUserName(userName);
        if (user == null) {
            throw new LogiSecurityException(ResultCode.USER_NOT_EXISTS);
        }
        if (accountAuthorizationService == null
                || !accountAuthorizationService.isAuthorized(userName, request.getMethod(), request.getRequestURI())) {
            LOGGER.warn("method=interceptorCheck||userName={}||method={}||uri={}||msg=permission denied",
                    userName, request.getMethod(), request.getRequestURI());
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "permission denied");
            return false;
        }
        initLoginContext(request, response, userName, user.getId(), false);
        return true;
    }

    static boolean matchesMapping(String requestMappingValue, String mapping) {
        String requestPath = normalizeMapping(requestMappingValue);
        String whitePath = normalizeMapping(mapping);
        return requestPath.equals(whitePath) || requestPath.startsWith(whitePath + "/");
    }

    private static String normalizeMapping(String mapping) {
        if (mapping == null || mapping.isEmpty()) {
            return "";
        }
        String normalized = mapping.trim();
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private static boolean safeEquals(String expected, String actual) {
        return expected != null && actual != null && expected.equals(actual);
    }

    private static boolean matchesStoredPassword(String storedPassword, String submittedPassword) {
        if (safeEquals(storedPassword, submittedPassword)) {
            return true;
        }
        if (storedPassword == null || submittedPassword == null) {
            return false;
        }
        try {
            return storedPassword.equals(PWEncryptUtil.encode(submittedPassword));
        } catch (Exception e) {
            return false;
        }
    }

    private void initLoginContext(HttpServletRequest request, HttpServletResponse response,
                                  String userName, Integer userId, boolean rotateSessionId) {
        HttpSession session = request.getSession(true);
        if (rotateSessionId) {
            request.changeSessionId();
            session = request.getSession(false);
        }
        session.setMaxInactiveInterval(COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC);
        session.setAttribute(USER, userName);
        session.setAttribute(USER_ID, userId);
        CookieSecurityUtil.addIdentityCookie(request, response, USER, userName, COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC);
        CookieSecurityUtil.addIdentityCookie(request, response, USER_ID, userId.toString(), COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC);
        CookieSecurityUtil.ensureCsrfToken(request, response);
    }

    private String getSessionUserName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object userName = session == null ? null : session.getAttribute(USER);
        return userName instanceof String ? (String) userName : null;
    }
}
