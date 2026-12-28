package com.xiaojukeji.know.streaming.km.common.security;

/**
 * Server-side authorization hook used by the account login interceptor.
 *
 * The account module depends on this small interface instead of the REST
 * module, which keeps the module dependency graph acyclic.
 */
public interface AccountAuthorizationService {
    /**
     * Returns whether the authenticated account may invoke the request.
     */
    boolean isAuthorized(String userName, String method, String requestUri);
}
