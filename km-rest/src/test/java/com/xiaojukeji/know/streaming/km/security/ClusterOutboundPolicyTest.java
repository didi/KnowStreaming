package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.core.service.cluster.security.ClusterOutboundPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClusterOutboundPolicyTest {
    @Test
    void allowsExplicitHostAndPort() {
        ClusterOutboundPolicy policy = new ClusterOutboundPolicy(
                true, "localhost", "", "2181");

        assertDoesNotThrow(() -> policy.validateAddressList("localhost:2181", "zookeeper"));
    }

    @Test
    void rejectsPrivateAddressWithoutExplicitAllowlist() {
        ClusterOutboundPolicy policy = new ClusterOutboundPolicy(
                true, "", "", "9092");

        assertThrows(IllegalArgumentException.class,
                () -> policy.validateAddressList("127.0.0.1:9092", "bootstrapServers"));
    }

    @Test
    void allowsExplicitPrivateCidrAndRejectsUnexpectedPort() {
        ClusterOutboundPolicy policy = new ClusterOutboundPolicy(
                true, "", "127.0.0.0/8", "9092");

        assertDoesNotThrow(() -> policy.validateAddressList("127.0.0.1:9092", "bootstrapServers"));
        assertThrows(IllegalArgumentException.class,
                () -> policy.validateAddressList("127.0.0.1:2181", "zookeeper"));
    }
}
