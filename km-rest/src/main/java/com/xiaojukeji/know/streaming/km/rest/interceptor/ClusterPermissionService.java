package com.xiaojukeji.know.streaming.km.rest.interceptor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

/** Reads the existing logi-security permission tables for server-side checks. */
@Service
public class ClusterPermissionService {
    private static final String APP_NAME = "know-streaming";

    private final JdbcTemplate jdbcTemplate;

    public ClusterPermissionService(@Qualifier("logiSecurityDataSource") DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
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
}
