package com.xiaojukeji.know.streaming.km.rest.interceptor;

import org.junit.jupiter.api.Test;

import javax.servlet.http.HttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TrickLoginSecurityTest {
    @Test
    void onlyLoopbackRequestsCanUseTrickLogin() {
        HttpServletRequest request = mock(HttpServletRequest.class);

        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        assertTrue(PermissionInterceptor.isTrustedTrickLoginSource(request));

        when(request.getRemoteAddr()).thenReturn("::1");
        assertTrue(PermissionInterceptor.isTrustedTrickLoginSource(request));

        when(request.getRemoteAddr()).thenReturn("10.0.0.8");
        assertFalse(PermissionInterceptor.isTrustedTrickLoginSource(request));

        when(request.getRemoteAddr()).thenReturn(null);
        assertFalse(PermissionInterceptor.isTrustedTrickLoginSource(request));
    }
}
