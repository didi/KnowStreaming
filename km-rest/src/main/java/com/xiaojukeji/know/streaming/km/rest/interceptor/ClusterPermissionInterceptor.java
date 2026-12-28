package com.xiaojukeji.know.streaming.km.rest.interceptor;

import com.didiglobal.logi.log.ILog;
import com.didiglobal.logi.log.LogFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/** Enforces the cluster permission points for network-initiating endpoints. */
@Component
public class ClusterPermissionInterceptor implements HandlerInterceptor {
    public static final int ADD_CLUSTER_PERMISSION = 1597;
    public static final int DELETE_CLUSTER_PERMISSION = 1599;
    public static final int MODIFY_CLUSTER_PERMISSION = 1601;
    public static final int VIEW_CLUSTER_PERMISSION = 2000;
    public static final int CREATE_ACL_PERMISSION = 2036;
    public static final int DELETE_ACL_PERMISSION = 2038;
    public static final int VIEW_KAFKA_USER_PASSWORD_PERMISSION = 2052;

    private static final ILog LOGGER = LogFactory.getLog(ClusterPermissionInterceptor.class);

    @Autowired
    private ClusterPermissionService clusterPermissionService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Integer permissionId = requiredPermission(request.getMethod(), request.getRequestURI());
        if (permissionId == null) {
            return true;
        }

        String operator = getSessionUserName(request);
        if (clusterPermissionService.hasPermission(operator, permissionId)) {
            return true;
        }

        LOGGER.warn("method=preHandle||uri={}||operator={}||permissionId={}||msg=permission denied",
                request.getRequestURI(), operator, permissionId);
        response.sendError(HttpServletResponse.SC_FORBIDDEN, "permission denied");
        return false;
    }

    private String getSessionUserName(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object userName = session == null ? null : session.getAttribute("X-SSO-USER");
        return userName instanceof String ? (String) userName : null;
    }

    public Integer requiredPermission(String method, String requestUri) {
        if (method == null || requestUri == null) {
            return null;
        }
        if ("POST".equalsIgnoreCase(method) && requestUri.endsWith("/utils/kafka-validator")) {
            return ADD_CLUSTER_PERMISSION;
        }
        if ("GET".equalsIgnoreCase(method) && requestUri.endsWith("/utils/zookeeper-data")) {
            return VIEW_CLUSTER_PERMISSION;
        }
        if ("GET".equalsIgnoreCase(method) && requestUri.matches(".*/kafka-users/[^/]+/token")) {
            return VIEW_KAFKA_USER_PASSWORD_PERMISSION;
        }
        if (requestUri.endsWith("/physical-clusters")) {
            if ("POST".equalsIgnoreCase(method)) {
                return ADD_CLUSTER_PERMISSION;
            }
            if ("PUT".equalsIgnoreCase(method)) {
                return MODIFY_CLUSTER_PERMISSION;
            }
            if ("DELETE".equalsIgnoreCase(method)) {
                return DELETE_CLUSTER_PERMISSION;
            }
        }
        if ("POST".equalsIgnoreCase(method) && requestUri.endsWith("/kafka-acls/batch")) {
            return CREATE_ACL_PERMISSION;
        }
        if ("DELETE".equalsIgnoreCase(method) && requestUri.endsWith("/kafka-acls")) {
            return DELETE_ACL_PERMISSION;
        }
        return null;
    }
}
