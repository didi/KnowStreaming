package com.xiaojukeji.know.streaming.km.account.login.plain;

import com.didiglobal.logi.security.common.entity.user.User;
import com.didiglobal.logi.security.service.UserService;
import com.xiaojukeji.know.streaming.km.common.security.AccountAuthorizationService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static com.didiglobal.logi.security.util.HttpRequestUtil.USER;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PlainLoginSessionTest {
    @Test
    void interceptorCheckKeepsTheSessionIdOfAnAuthenticatedRequest() throws Exception {
        User user = new User();
        user.setId(1);
        UserService userService = mock(UserService.class);
        when(userService.getUserByUserName("admin")).thenReturn(user);
        AccountAuthorizationService authorization = mock(AccountAuthorizationService.class);
        when(authorization.isAuthorized(anyString(), anyString(), anyString())).thenReturn(true);

        PlainLoginServiceImpl service = new PlainLoginServiceImpl();
        ReflectionTestUtils.setField(service, "userService", userService);
        ReflectionTestUtils.setField(service, "accountAuthorizationService", authorization);

        MockHttpSession session = new MockHttpSession();
        session.setAttribute(USER, "admin");
        String sessionId = session.getId();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/logi-security/api/v1/user/1");
        request.setSession(session);

        boolean allowed = service.interceptorCheck(request, new MockHttpServletResponse(),
                "/logi-security/api/v1/user/1", Collections.emptyList());

        assertTrue(allowed);
        assertEquals(sessionId, request.getSession(false).getId());
    }
}
