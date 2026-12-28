package com.xiaojukeji.know.streaming.km.persistence.kafka;

import com.xiaojukeji.know.streaming.km.common.bean.entity.cluster.KafkaKRaftReadOnlySnapshot;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.kafka.common.Node;

import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Minimal KRaft proof of concept using only the public Kafka AdminClient API.
 * It deliberately performs metadata reads and never opens a ZooKeeper client
 * or invokes a mutating AdminClient operation.
 */
public class KafkaKRaftReadOnlyProbe {
    private static final int DEFAULT_TIMEOUT_MS = 5000;
    private static final String METADATA_MODE = "KRAFT";

    public KafkaKRaftReadOnlySnapshot probe(String bootstrapServers, Properties clientProperties) throws Exception {
        if (bootstrapServers == null || bootstrapServers.trim().isEmpty()) {
            throw new IllegalArgumentException("bootstrapServers must not be blank");
        }

        Properties properties = new Properties();
        if (clientProperties != null) {
            properties.putAll(clientProperties);
        }
        properties.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        properties.putIfAbsent(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, String.valueOf(DEFAULT_TIMEOUT_MS));
        properties.putIfAbsent(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, String.valueOf(DEFAULT_TIMEOUT_MS));

        AdminClient adminClient = AdminClient.create(properties);
        try {
            return probe(new AdminClientReadOnlyClient(adminClient), DEFAULT_TIMEOUT_MS);
        } finally {
            adminClient.close(Duration.ofMillis(DEFAULT_TIMEOUT_MS));
        }
    }

    /**
     * Testable read-only collection path. The client adapter exposes only the
     * four metadata reads used by this PoC.
     */
    public KafkaKRaftReadOnlySnapshot probe(ReadOnlyClient client, long timeoutMs) throws Exception {
        if (client == null) {
            throw new IllegalArgumentException("client must not be null");
        }
        if (timeoutMs <= 0) {
            throw new IllegalArgumentException("timeoutMs must be positive");
        }

        Collection<Node> nodes = client.nodes(timeoutMs);
        Node controller = client.controller(timeoutMs);
        String clusterId = client.clusterId(timeoutMs);
        Set<String> topics = client.topicNames(timeoutMs);

        return new KafkaKRaftReadOnlySnapshot(
                clusterId,
                controller == null ? null : controller.id(),
                nodes == null ? 0 : nodes.size(),
                topics == null ? 0 : topics.size(),
                METADATA_MODE);
    }

    public interface ReadOnlyClient {
        Collection<Node> nodes(long timeoutMs) throws Exception;

        Node controller(long timeoutMs) throws Exception;

        String clusterId(long timeoutMs) throws Exception;

        Set<String> topicNames(long timeoutMs) throws Exception;
    }

    private static final class AdminClientReadOnlyClient implements ReadOnlyClient {
        private final AdminClient adminClient;
        private final DescribeClusterResult describeClusterResult;

        private AdminClientReadOnlyClient(AdminClient adminClient) {
            this.adminClient = adminClient;
            this.describeClusterResult = adminClient.describeCluster();
        }

        @Override
        public Collection<Node> nodes(long timeoutMs) throws Exception {
            return describeClusterResult.nodes().get(timeoutMs, TimeUnit.MILLISECONDS);
        }

        @Override
        public Node controller(long timeoutMs) throws Exception {
            return describeClusterResult.controller().get(timeoutMs, TimeUnit.MILLISECONDS);
        }

        @Override
        public String clusterId(long timeoutMs) throws Exception {
            return describeClusterResult.clusterId().get(timeoutMs, TimeUnit.MILLISECONDS);
        }

        @Override
        public Set<String> topicNames(long timeoutMs) throws Exception {
            Set<String> names = adminClient.listTopics(new ListTopicsOptions().listInternal(false))
                    .names().get(timeoutMs, TimeUnit.MILLISECONDS);
            return names == null ? Collections.<String>emptySet() : names;
        }
    }
}
