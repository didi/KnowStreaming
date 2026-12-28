package com.xiaojukeji.know.streaming.km.rest.interceptor;

import com.didiglobal.logi.log.ILog;
import com.didiglobal.logi.log.LogFactory;
import com.didiglobal.logi.security.common.constant.Constants;
import com.didiglobal.logi.security.service.LoginService;
import com.xiaojukeji.know.streaming.km.account.login.trick.TrickJumpLoginService;
import com.xiaojukeji.know.streaming.km.common.constant.ApiPrefix;
import com.xiaojukeji.know.streaming.km.common.constant.Constant;
import com.xiaojukeji.know.streaming.km.common.security.CookieSecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static com.didiglobal.logi.security.util.HttpRequestUtil.*;

/**
 * 登陆拦截 && 权限校验
 */
@Component
public class PermissionInterceptor implements HandlerInterceptor {
    private static final ILog       LOGGER            = LogFactory.getLog(PermissionInterceptor.class);

    private static final String     LOGIN_URL         = Constants.ACCOUNT_LOGIN;
    private static final String     LOGIN_MAPPING     = Constants.API_PREFIX_V1 + LOGIN_URL;
    private static final String     LOGIN_ENDPOINT    = LOGIN_MAPPING + "/login";
    private static final String     OPEN_URL_PREFIX   = ApiPrefix.API_V3_OPEN_PREFIX;

    @Autowired
    private LoginService loginService;

    @Autowired
    private TrickJumpLoginService trickJumpLoginService;

    /**
     * Trick login is an emergency integration hook. It must be explicitly
     * enabled and can only be used from the local host.
     */
    @Value("${security.trick-login.enabled:false}")
    private boolean trickLoginEnabled;

    /**
     * 拦截预处理
     * @return boolean false:拦截, 不向下执行, true:放行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // Use the concrete request URI for the whitelist check. A class-level
        // mapping such as /account would otherwise whitelist every endpoint in
        // the account controller, including password and user-management APIs.
        String requestMappingValue = request.getRequestURI();

        // 检查是否免登录调用
        if (trickLoginEnabled && isTrustedTrickLoginSource(request)
                && trickJumpLoginService.isOpenTrickJumpLogin(request)) {
            String userName = trickJumpLoginService.checkTrickJumpLogin(request);
            if (userName != null) {
                // 允许免登录调用接口
                initLoginContext(request, response, userName, Constant.INVALID_CODE);
                if (shouldCheckCsrf(request) && !CookieSecurityUtil.isValidCsrfToken(request)) {
                    return rejectCsrf(request, response);
                }
                return true;
            }
        }

        List<String> whiteMappingValues = new ArrayList<>();
        // Only the actual login action is public. Keeping the controller
        // prefix here would also bypass authentication for logout and account
        // administration endpoints under /account/**.
        whiteMappingValues.add(LOGIN_ENDPOINT);
        whiteMappingValues.add(OPEN_URL_PREFIX);

        boolean passed = loginService.interceptorCheck(request, response, requestMappingValue, whiteMappingValues);
        if (!passed) {
            return false;
        }
        if (shouldCheckCsrf(request) && !CookieSecurityUtil.isValidCsrfToken(request)) {
            return rejectCsrf(request, response);
        }
        CookieSecurityUtil.ensureCsrfToken(request, response);
        return true;
    }

    static boolean isTrustedTrickLoginSource(HttpServletRequest request) {
        if (request == null) {
            return false;
        }
        String remoteAddress = request.getRemoteAddr();
        return "127.0.0.1".equals(remoteAddress)
                || "::1".equals(remoteAddress)
                || "0:0:0:0:0:0:0:1".equals(remoteAddress);
    }

    /**************************************************** private method ****************************************************/

    /**
     * 通过反射获取带有@RequestMapping的Controller
     * @param handler 请求处理器
     * @return @RequestMapping的value
     */
    private String getClassRequestMappingValue(Object handler) {
        RequestMapping requestMapping;
        if (handler instanceof HandlerMethod) {
            HandlerMethod hm = (HandlerMethod) handler;
            requestMapping = hm.getMethod().getDeclaringClass().getAnnotation(RequestMapping.class);
        } else if (handler instanceof org.springframework.web.servlet.mvc.Controller) {
            org.springframework.web.servlet.mvc.Controller hm = (org.springframework.web.servlet.mvc.Controller) handler;
            Class<? extends org.springframework.web.servlet.mvc.Controller> hmClass = hm.getClass();
            requestMapping = hmClass.getAnnotation(RequestMapping.class);
        } else {
            requestMapping = handler.getClass().getAnnotation(RequestMapping.class);
        }
        if ((null == requestMapping) || requestMapping.value().length == 0) {
            return null;
        }
        return requestMapping.value()[0];
    }

    /**
     * @see com.didiglobal.logi.security.service.impl.LoginServiceImpl@initLoginContext
     * 由于initLoginContext是私有方法，因此当前拷贝了一份代码出来
     */
    private void initLoginContext(HttpServletRequest request, HttpServletResponse response, String userName, Integer userId) {
        HttpSession session = request.getSession(true);
        request.changeSessionId();
        session = request.getSession(false);
        session.setMaxInactiveInterval( COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC );
        session.setAttribute(USER, userName);
        session.setAttribute(USER_ID, userId);

        CookieSecurityUtil.addIdentityCookie(request, response, USER, userName, COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC);
        CookieSecurityUtil.addIdentityCookie(request, response, USER_ID, userId.toString(), COOKIE_OR_SESSION_MAX_AGE_UNIT_SEC);
        CookieSecurityUtil.ensureCsrfToken(request, response);
    }

    private boolean shouldCheckCsrf(HttpServletRequest request) {
        String method = request.getMethod();
        if (!("POST".equalsIgnoreCase(method) || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method) || "DELETE".equalsIgnoreCase(method))) {
            return false;
        }
        String requestUri = normalizeMapping(request.getRequestURI());
        if (requestUri.equals(normalizeMapping(LOGIN_ENDPOINT))) {
            return false;
        }
        return true;
    }

    private boolean rejectCsrf(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LOGGER.warn("method=preHandle||uri={}||msg=csrf token validation failed", request.getRequestURI());
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "csrf token invalid");
        return false;
    }

    private String normalizeMapping(String mapping) {
        if (mapping == null || mapping.isEmpty()) {
            return "";
        }
        String normalized = mapping.trim();
        while (normalized.length() > 1 && normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }
}
