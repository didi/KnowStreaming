package com.xiaojukeji.know.streaming.km.common.security;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

/** Common cookie and CSRF handling for the web and account modules. */
public final class CookieSecurityUtil {
    public static final String CSRF_COOKIE_NAME = "X-CSRF-TOKEN";
    public static final String CSRF_HEADER_NAME = "X-CSRF-TOKEN";
    private static final String CSRF_SESSION_ATTRIBUTE = CookieSecurityUtil.class.getName() + ".token";
    private static final int CSRF_TOKEN_BYTES = 32;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private CookieSecurityUtil() {
    }

    public static String ensureCsrfToken(HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(true);
        Object value = session.getAttribute(CSRF_SESSION_ATTRIBUTE);
        String token = value instanceof String ? (String) value : null;
        if (token == null || token.isEmpty()) {
            byte[] bytes = new byte[CSRF_TOKEN_BYTES];
            SECURE_RANDOM.nextBytes(bytes);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            session.setAttribute(CSRF_SESSION_ATTRIBUTE, token);
        }
        addCookie(request, response, CSRF_COOKIE_NAME, token, session.getMaxInactiveInterval(), false);
        return token;
    }

    public static boolean isValidCsrfToken(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object expectedValue = session.getAttribute(CSRF_SESSION_ATTRIBUTE);
        String expected = expectedValue instanceof String ? (String) expectedValue : null;
        String supplied = request.getHeader(CSRF_HEADER_NAME);
        if (expected == null || supplied == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8));
    }

    public static void addIdentityCookie(HttpServletRequest request, HttpServletResponse response,
                                         String name, String value, int maxAgeSeconds) {
        addCookie(request, response, name, value, maxAgeSeconds, true);
    }

    public static void clearCookie(HttpServletRequest request, HttpServletResponse response, String name) {
        addCookie(request, response, name, "", 0, !CSRF_COOKIE_NAME.equals(name));
    }

    private static void addCookie(HttpServletRequest request, HttpServletResponse response,
                                  String name, String value, int maxAgeSeconds, boolean httpOnly) {
        ResponseCookie cookie = ResponseCookie.from(name, value == null ? "" : value)
                .httpOnly(httpOnly)
                .secure(request.isSecure())
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofSeconds(Math.max(0, maxAgeSeconds)))
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

}
