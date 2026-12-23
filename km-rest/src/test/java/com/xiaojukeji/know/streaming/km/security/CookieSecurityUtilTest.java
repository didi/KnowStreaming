package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.security.CookieSecurityUtil;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CookieSecurityUtilTest {
    @Test
    void createsAndValidatesSessionBoundCsrfToken() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        String token = CookieSecurityUtil.ensureCsrfToken(request, response);
        assertNotNull(token);
        assertFalse(token.isEmpty());

        MockHttpServletRequest validRequest = new MockHttpServletRequest();
        validRequest.setSession(request.getSession(false));
        validRequest.addHeader(CookieSecurityUtil.CSRF_HEADER_NAME, token);
        assertTrue(CookieSecurityUtil.isValidCsrfToken(validRequest));

        MockHttpServletRequest invalidRequest = new MockHttpServletRequest();
        invalidRequest.setSession(request.getSession(false));
        invalidRequest.addHeader(CookieSecurityUtil.CSRF_HEADER_NAME, "wrong-token");
        assertFalse(CookieSecurityUtil.isValidCsrfToken(invalidRequest));
    }

    @Test
    void emitsSameSiteAndHttpOnlyAttributes() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setSecure(true);
        MockHttpServletResponse response = new MockHttpServletResponse();

        CookieSecurityUtil.addIdentityCookie(request, response, "X-SSO-USER", "alice", 60);
        CookieSecurityUtil.ensureCsrfToken(request, response);

        List<String> cookies = response.getHeaders("Set-Cookie");
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.contains("X-SSO-USER=alice")
                && cookie.contains("Secure") && cookie.contains("HttpOnly") && cookie.contains("SameSite=Lax")));
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.contains("X-CSRF-TOKEN=")
                && cookie.contains("Secure") && !cookie.contains("HttpOnly") && cookie.contains("SameSite=Lax")));
    }
}
