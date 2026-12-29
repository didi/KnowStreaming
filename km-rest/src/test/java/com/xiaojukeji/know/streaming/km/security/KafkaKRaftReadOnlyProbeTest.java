package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.bean.entity.cluster.KafkaKRaftReadOnlySnapshot;
import com.xiaojukeji.know.streaming.km.persistence.kafka.KafkaKRaftReadOnlyProbe;
import org.apache.kafka.common.Node;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KafkaKRaftReadOnlyProbeTest {
    @Test
    void collectsOnlyReadOnlyMetadata() throws Exception {
        KafkaKRaftReadOnlyProbe probe = new KafkaKRaftReadOnlyProbe();
        KafkaKRaftReadOnlySnapshot snapshot = probe.probe(new KafkaKRaftReadOnlyProbe.ReadOnlyClient() {
            @Override
            public java.util.Collection<Node> nodes(long timeoutMs) {
                return Arrays.asList(new Node(1, "broker-1", 9092), new Node(2, "broker-2", 9092));
            }

            @Override
            public Node controller(long timeoutMs) {
                return new Node(2, "broker-2", 9092);
            }

            @Override
            public String clusterId(long timeoutMs) {
                return "kraft-cluster";
            }

            @Override
            public Set<String> topicNames(long timeoutMs) {
                return new HashSet<>(Arrays.asList("orders", "payments"));
            }
        }, 1000);

        assertEquals("kraft-cluster", snapshot.getClusterId());
        assertEquals(Integer.valueOf(2), snapshot.getControllerId());
        assertEquals(2, snapshot.getBrokerCount());
        assertEquals(2, snapshot.getTopicCount());
        assertEquals("KRAFT", snapshot.getMetadataMode());
    }

    @Test
    void rejectsInvalidProbeArguments() {
        KafkaKRaftReadOnlyProbe probe = new KafkaKRaftReadOnlyProbe();
        assertThrows(IllegalArgumentException.class, () -> probe.probe(null, 1000));
        assertThrows(IllegalArgumentException.class, () -> probe.probe(new KafkaKRaftReadOnlyProbe.ReadOnlyClient() {
            @Override
            public java.util.Collection<Node> nodes(long timeoutMs) { return Collections.emptyList(); }
            @Override
            public Node controller(long timeoutMs) { return null; }
            @Override
            public String clusterId(long timeoutMs) { return "id"; }
            @Override
            public Set<String> topicNames(long timeoutMs) { return Collections.emptySet(); }
        }, 0));
    }
}
