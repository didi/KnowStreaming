package com.xiaojukeji.know.streaming.km.rest.interceptor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClusterPermissionServiceTest {
    @Test
    void requiresTheClusterPermissionForClusterWrites() {
        assertEquals(1593, ClusterPermissionService.requiredWritePermission(
                "POST", "/ks-km/api/v3/physical-clusters"));
        assertEquals(1593, ClusterPermissionService.requiredWritePermission(
                "DELETE", "/ks-km/api/v3/physical-clusters/1?force=true"));
    }

    @Test
    void requiresTheSecurityPermissionForSecurityWrites() {
        assertEquals(1595, ClusterPermissionService.requiredWritePermission(
                "PUT", "/logi-security/api/v1/account/users/1"));
        assertEquals(1595, ClusterPermissionService.requiredWritePermission(
                "PATCH", "/logi-security/api/v1/account/users/1"));
    }

    @Test
    void onlyWriteRequestsInKnownScopesNeedTheBaselinePermission() {
        assertNull(ClusterPermissionService.requiredWritePermission(
                "GET", "/ks-km/api/v3/physical-clusters"));
        assertNull(ClusterPermissionService.requiredWritePermission(
                "POST", "/ks-km/api/v30/physical-clusters"));
        assertNull(ClusterPermissionService.requiredWritePermission(
                "POST", "/other/api/v1/resource"));
        assertNull(ClusterPermissionService.requiredWritePermission(
                "POST", null));
    }
}
