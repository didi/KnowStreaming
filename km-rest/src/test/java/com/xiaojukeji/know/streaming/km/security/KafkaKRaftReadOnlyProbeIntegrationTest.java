package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.bean.entity.cluster.KafkaKRaftReadOnlySnapshot;
import com.xiaojukeji.know.streaming.km.persistence.kafka.KafkaKRaftReadOnlyProbe;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.FixedHostPortGenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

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

    @Test
    void readsMetadataFromRealKafkaKRaftBroker() throws Exception {
        String image = System.getProperty("kraft.kafka.image",
                System.getenv().getOrDefault("KRAFT_KAFKA_IMAGE", "apache/kafka:4.0.0"));
        String command = "set -e; "
                + "config=/opt/kafka/config/kraft/server.properties; "
                + "if grep -q '^advertised.listeners=' \"$config\"; then "
                + "sed -i 's#^advertised.listeners=.*#advertised.listeners=PLAINTEXT://localhost:" + HOST_PORT + "#' \"$config\"; "
                + "else echo 'advertised.listeners=PLAINTEXT://localhost:" + HOST_PORT + "' >> \"$config\"; fi; "
                + "exec /opt/kafka/bin/kafka-server-start.sh \"$config\"";

        try (FixedHostPortGenericContainer<?> kafka = new FixedHostPortGenericContainer<>(DockerImageName.parse(image))
                .withFixedExposedPort(HOST_PORT, BROKER_PORT)
                .withCommand("sh", "-c", command)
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
