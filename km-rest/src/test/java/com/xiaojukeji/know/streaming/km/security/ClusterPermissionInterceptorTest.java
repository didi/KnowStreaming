package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.rest.interceptor.ClusterPermissionInterceptor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ClusterPermissionInterceptorTest {
    private final ClusterPermissionInterceptor interceptor = new ClusterPermissionInterceptor();

    @Test
    void mapsNetworkInitiatingEndpointsToExistingPermissionPoints() {
        assertEquals(1597, interceptor.requiredPermission("POST", "/ks-km/api/v3/utils/kafka-validator"));
        assertEquals(2000, interceptor.requiredPermission("GET", "/ks-km/api/v3/utils/zookeeper-data"));
        assertEquals(2052, interceptor.requiredPermission("GET",
                "/ks-km/api/v3/clusters/1/kafka-users/app/token"));
        assertNull(interceptor.requiredPermission("GET",
                "/ks-km/api/v3/clusters/1/kafka-users/app/token-foo"));
        assertEquals(1597, interceptor.requiredPermission("POST", "/ks-km/api/v3/physical-clusters"));
        assertEquals(1601, interceptor.requiredPermission("PUT", "/ks-km/api/v3/physical-clusters"));
        assertEquals(1599, interceptor.requiredPermission("DELETE", "/ks-km/api/v3/physical-clusters"));
        assertEquals(2036, interceptor.requiredPermission("POST", "/ks-km/api/v3/kafka-acls/batch"));
        assertEquals(2038, interceptor.requiredPermission("DELETE", "/ks-km/api/v3/kafka-acls"));
    }

    @Test
    void leavesReadEndpointsUnchanged() {
        assertNull(interceptor.requiredPermission("GET", "/ks-km/api/v3/physical-clusters/1/basic"));
        assertNull(interceptor.requiredPermission("GET", "/ks-km/api/v3/kafka-acls"));
    }
}
