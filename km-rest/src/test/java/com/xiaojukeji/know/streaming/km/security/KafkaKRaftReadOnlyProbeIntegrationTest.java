package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.bean.entity.cluster.KafkaKRaftReadOnlySnapshot;
import com.xiaojukeji.know.streaming.km.persistence.kafka.KafkaKRaftReadOnlyProbe;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.FixedHostPortGenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Real single-node KRaft smoke test. It uses the Apache Kafka image instead of
 * the legacy ZooKeeper-based KafkaTestContainer so the probe is exercised
 * against a broker that has no ZooKeeper service.
 */
class KafkaKRaftReadOnlyProbeIntegrationTest {
    private static final int BROKER_PORT = 9092;
    private static final int HOST_PORT = 19092;
    private static final String TOPIC_NAME = "ks-kraft-readonly-integration";
    private static final String CLUSTER_ID = "4L6g3nShT-eMCtK--X86sw";

    @Test
    void readsMetadataFromRealKafkaKRaftBroker() throws Exception {
        String image = System.getProperty("kraft.kafka.image",
                System.getenv().getOrDefault("KRAFT_KAFKA_IMAGE", "apache/kafka:4.0.0"));
        try (FixedHostPortGenericContainer<?> kafka = new FixedHostPortGenericContainer<>(image)
                .withFixedExposedPort(HOST_PORT, BROKER_PORT)
                .withEnv("KAFKA_NODE_ID", "1")
                .withEnv("KAFKA_PROCESS_ROLES", "broker,controller")
                .withEnv("KAFKA_LISTENERS", "CONTROLLER://:9093,PLAINTEXT_HOST://:9092,PLAINTEXT://:19092")
                .withEnv("KAFKA_ADVERTISED_LISTENERS", "PLAINTEXT_HOST://localhost:" + HOST_PORT + ",PLAINTEXT://localhost:" + HOST_PORT)
                .withEnv("KAFKA_CONTROLLER_QUORUM_VOTERS", "1@localhost:9093")
                .withEnv("KAFKA_CONTROLLER_LISTENER_NAMES", "CONTROLLER")
                .withEnv("KAFKA_LISTENER_SECURITY_PROTOCOL_MAP", "CONTROLLER:PLAINTEXT,PLAINTEXT_HOST:PLAINTEXT,PLAINTEXT:PLAINTEXT")
                .withEnv("KAFKA_INTER_BROKER_LISTENER_NAME", "PLAINTEXT")
                .withEnv("CLUSTER_ID", CLUSTER_ID)
                .withEnv("KAFKA_LOG_DIRS", "/tmp/kraft-combined-logs")
                .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_TRANSACTION_STATE_LOG_MIN_ISR", "1")
                .withEnv("KAFKA_GROUP_INITIAL_REBALANCE_DELAY_MS", "0")
                .withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "true")
                .waitingFor(Wait.forListeningPort().withStartupTimeout(Duration.ofMinutes(3)))) {
            kafka.start();

            String bootstrapServers = kafka.getHost() + ":" + kafka.getMappedPort(BROKER_PORT);
            Properties clientProperties = new Properties();
            clientProperties.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            clientProperties.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, "10000");
            clientProperties.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, "10000");

            try (AdminClient adminClient = AdminClient.create(clientProperties)) {
                adminClient.createTopics(Collections.singleton(new NewTopic(TOPIC_NAME, 1, (short) 1)))
                        .all().get(30, TimeUnit.SECONDS);
            } catch (Exception e) {
                System.err.println("Kafka KRaft container logs:\n" + kafka.getLogs());
                throw e;
            }

            KafkaKRaftReadOnlySnapshot snapshot = new KafkaKRaftReadOnlyProbe()
                    .probe(bootstrapServers, clientProperties);

            assertEquals("KRAFT", snapshot.getMetadataMode());
            assertNotNull(snapshot.getClusterId());
            assertTrue(snapshot.getBrokerCount() >= 1);
            assertNotNull(snapshot.getControllerId());
            assertTrue(snapshot.getTopicCount() >= 1);
        }
    }
}
