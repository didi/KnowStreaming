package com.xiaojukeji.know.streaming.km.security;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.ListTopicsOptions;
import org.apache.zookeeper.ZooKeeper;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.FixedHostPortGenericContainer;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.Network;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Real single-broker ZooKeeper smoke test for the legacy Kafka compatibility matrix.
 * The CI job supplies immutable Confluent image references and runs this test on JDK 8.
 */
class KafkaZooKeeperReadOnlyProbeIntegrationTest {
    private static final int INTERNAL_BROKER_PORT = 9092;
    private static final int EXTERNAL_BROKER_PORT = 19092;
    private static final int HOST_BROKER_PORT = EXTERNAL_BROKER_PORT;
    private static final int ZOOKEEPER_PORT = 2181;
    private static final Duration STARTUP_TIMEOUT = Duration.ofMinutes(2);

    @Test
    void readsMetadataFromRealKafkaZooKeeperBroker() throws Exception {
        String kafkaImage = requiredProperty("legacy.kafka.image");
        String zookeeperImage = requiredProperty("legacy.zookeeper.image");
        requiredProperty("legacy.cp.version");
        String kafkaVersion = requiredProperty("legacy.kafka.version");

        Network network = Network.newNetwork();
        try (GenericContainer<?> zookeeper = new GenericContainer<>(DockerImageName.parse(zookeeperImage))
                .withNetwork(network)
                .withNetworkAliases("zookeeper")
                .withEnv("ZOOKEEPER_CLIENT_PORT", String.valueOf(ZOOKEEPER_PORT))
                .withEnv("ZOOKEEPER_TICK_TIME", "2000")
                .withExposedPorts(ZOOKEEPER_PORT)
                .waitingFor(Wait.forListeningPort().withStartupTimeout(STARTUP_TIMEOUT));
             FixedHostPortGenericContainer<?> kafka = createKafkaContainer(network, kafkaImage)) {
            try {
                zookeeper.start();
                kafka.start();
            } catch (Exception e) {
                System.err.println("Kafka " + kafkaVersion + " container logs:\n" + kafka.getLogs());
                throw e;
            }

            try {
                String zookeeperAddress = zookeeper.getHost() + ":" + zookeeper.getMappedPort(ZOOKEEPER_PORT);
                String bootstrapServers = "localhost:" + HOST_BROKER_PORT;
                waitForZooKeeperBroker(zookeeperAddress);
                waitForKafkaBroker(bootstrapServers);

            try (ZooKeeper client = new ZooKeeper(zookeeperAddress, 10000, event -> { })) {
                List<String> brokerIds = waitForZooKeeperBroker(client);
                assertFalse(brokerIds.isEmpty(), "Kafka " + kafkaVersion + " did not register a broker in ZooKeeper");
                assertTrue(brokerIds.contains("1"), "Kafka " + kafkaVersion + " did not register broker 1");
                byte[] brokerMetadata = client.getData("/brokers/ids/1", false, null);
                assertTrue(brokerMetadata != null && brokerMetadata.length > 0,
                        "Kafka " + kafkaVersion + " broker metadata is empty");
            }

            Properties properties = new Properties();
            properties.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            properties.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, "10000");
            properties.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, "10000");
                try (AdminClient adminClient = AdminClient.create(properties)) {
                assertFalse(adminClient.describeCluster().nodes().get(30, TimeUnit.SECONDS).isEmpty(),
                        "Kafka " + kafkaVersion + " returned no brokers through AdminClient");
                Set<String> topics = adminClient.listTopics(new ListTopicsOptions().listInternal(false))
                        .names().get(30, TimeUnit.SECONDS);
                assertTrue(topics != null, "Kafka " + kafkaVersion + " returned null topic metadata");
                }
            } catch (Exception e) {
                System.err.println("Kafka " + kafkaVersion + " ZooKeeper compatibility failure logs:\n" +
                        kafka.getLogs());
                throw e;
            }
        } finally {
            network.close();
        }
    }

    private static FixedHostPortGenericContainer<?> createKafkaContainer(Network network,
                                                                           String image) {
        FixedHostPortGenericContainer<?> kafka = new FixedHostPortGenericContainer<>(image)
                .withNetwork(network)
                .withNetworkAliases("kafka")
                .withFixedExposedPort(HOST_BROKER_PORT, EXTERNAL_BROKER_PORT)
                .withEnv("KAFKA_BROKER_ID", "1")
                .withEnv("KAFKA_ZOOKEEPER_CONNECT", "zookeeper:2181")
                .withEnv("KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR", "1")
                .withEnv("KAFKA_AUTO_CREATE_TOPICS_ENABLE", "true")
                .withEnv("KAFKA_LISTENERS", "INTERNAL://0.0.0.0:" + INTERNAL_BROKER_PORT + ",EXTERNAL://0.0.0.0:" + EXTERNAL_BROKER_PORT)
                .withEnv("KAFKA_ADVERTISED_LISTENERS", "INTERNAL://kafka:" + INTERNAL_BROKER_PORT + ",EXTERNAL://localhost:" + HOST_BROKER_PORT)
                .withEnv("KAFKA_LISTENER_SECURITY_PROTOCOL_MAP", "INTERNAL:PLAINTEXT,EXTERNAL:PLAINTEXT")
                .withEnv("KAFKA_INTER_BROKER_LISTENER_NAME", "INTERNAL");

        return kafka;
    }

    private static void waitForKafkaBroker(String bootstrapServers) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(180);
        Exception last = null;
        while (System.nanoTime() < deadline) {
            Properties properties = new Properties();
            properties.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
            properties.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, "3000");
            properties.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, "3000");
            try (AdminClient adminClient = AdminClient.create(properties)) {
                if (!adminClient.describeCluster().nodes().get(3, TimeUnit.SECONDS).isEmpty()) {
                    return;
                }
            } catch (Exception e) {
                last = e;
            }
            Thread.sleep(2000);
        }
        throw new IllegalStateException("Kafka broker did not become ready", last);
    }

    private static void waitForZooKeeperBroker(String address) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(180);
        Exception last = null;
        while (System.nanoTime() < deadline) {
            try (ZooKeeper client = new ZooKeeper(address, 10000, event -> { })) {
                if (!waitForZooKeeperBroker(client).isEmpty()) {
                    return;
                }
            } catch (Exception e) {
                last = e;
            }
            Thread.sleep(2000);
        }
        throw new IllegalStateException("Kafka broker did not register in ZooKeeper", last);
    }

    private static List<String> waitForZooKeeperBroker(ZooKeeper client) throws Exception {
        return client.getChildren("/brokers/ids", false);
    }

    private static String requiredProperty(String name) {
        String value = System.getProperty(name);
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Missing system property " + name);
        }
        return value;
    }
}
