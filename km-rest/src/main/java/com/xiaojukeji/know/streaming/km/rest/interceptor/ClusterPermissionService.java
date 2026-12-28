package com.xiaojukeji.know.streaming.km.rest.interceptor;

import com.xiaojukeji.know.streaming.km.common.security.AccountAuthorizationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

/** Reads the existing logi-security permission tables for server-side checks. */
@Service
public class ClusterPermissionService implements AccountAuthorizationService {
    private static final String APP_NAME = "know-streaming";
    static final int CLUSTER_WRITE_PERMISSION = 1593;
    static final int SECURITY_WRITE_PERMISSION = 1595;

    private final JdbcTemplate jdbcTemplate;

    public ClusterPermissionService(@Qualifier("logiSecurityDataSource") DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    /**
     * Applies the coarse account-level guard before the controller-level
     * interceptor performs its resource-specific check. Read requests only
     * require an authenticated account. The two existing application scopes
     * use their existing write permissions so this guard does not introduce a
     * second permission model.
     */
    @Override
    public boolean isAuthorized(String userName, String method, String requestUri) {
        Integer permissionId = requiredWritePermission(method, requestUri);
        return permissionId == null || hasPermissionInScope(userName, permissionId);
    }

    /** Returns the existing permission required for a write request, if any. */
    static Integer requiredWritePermission(String method, String requestUri) {
        if (!isWriteMethod(method) || requestUri == null) {
            return null;
        }

        String path = requestUri;
        int queryStart = path.indexOf('?');
        if (queryStart >= 0) {
            path = path.substring(0, queryStart);
        }
        if (isPathUnder(path, "/ks-km/api/v3")) {
            return CLUSTER_WRITE_PERMISSION;
        }
        if (isPathUnder(path, "/logi-security/api/v1")) {
            return SECURITY_WRITE_PERMISSION;
        }
        return null;
    }

    private static boolean isWriteMethod(String method) {
        return "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
    }

    private static boolean isPathUnder(String path, String prefix) {
        return prefix.equals(path) || path.startsWith(prefix + "/");
    }

    public boolean hasPermission(String userName, int permissionId) {
        if (userName == null || userName.trim().isEmpty()) {
            return false;
        }
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) "
                            + "FROM logi_security_user u "
                            + "JOIN logi_security_user_role ur ON ur.user_id = u.id AND ur.is_delete = 0 AND ur.app_name = ? "
                            + "JOIN logi_security_role_permission rp ON rp.role_id = ur.role_id AND rp.is_delete = 0 AND rp.app_name = ? "
                            + "WHERE u.user_name = ? AND u.is_delete = 0 AND u.app_name = ? AND rp.permission_id = ?",
                    Integer.class, APP_NAME, APP_NAME, userName, APP_NAME, permissionId);
            return count != null && count > 0;
        } catch (Exception ignored) {
            // A failed security lookup must fail closed.
            return false;
        }
    }

    private boolean hasPermissionInScope(String userName, int parentPermissionId) {
        if (userName == null || userName.trim().isEmpty()) {
            return false;
        }
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(1) "
                            + "FROM logi_security_user u "
                            + "JOIN logi_security_user_role ur ON ur.user_id = u.id AND ur.is_delete = 0 AND ur.app_name = ? "
                            + "JOIN logi_security_role_permission rp ON rp.role_id = ur.role_id AND rp.is_delete = 0 AND rp.app_name = ? "
                            + "JOIN logi_security_permission p ON p.id = rp.permission_id AND p.is_delete = 0 AND p.app_name = ? "
                            + "WHERE u.user_name = ? AND u.is_delete = 0 AND u.app_name = ? "
                            + "AND (p.id = ? OR p.parent_id = ?)",
                    Integer.class, APP_NAME, APP_NAME, APP_NAME, userName, APP_NAME,
                    parentPermissionId, parentPermissionId);
            return count != null && count > 0;
        } catch (Exception ignored) {
            return false;
        }
    }
}
