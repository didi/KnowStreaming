package com.xiaojukeji.know.streaming.km.core.service.cluster.security;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.consumer.ConsumerConfig;

import java.util.Locale;
import java.util.Map;
import java.util.Properties;

/** Copies only the Kafka client settings needed for a validation connection. */
public final class KafkaClientPropertiesSanitizer {
    public static final int MAX_PROPERTY_COUNT = 64;
    public static final int MAX_KEY_LENGTH = 128;
    public static final int MAX_VALUE_LENGTH = 4096;
    public static final int MAX_TOTAL_LENGTH = 16384;

    private KafkaClientPropertiesSanitizer() {
    }

    public static Properties sanitize(Properties input, String bootstrapServers, int timeoutMs) {
        Properties result = new Properties();
        int totalLength = 0;
        if (input != null) {
            if (input.size() > MAX_PROPERTY_COUNT) {
                throw new IllegalArgumentException("too many Kafka client properties");
            }
            for (Map.Entry<Object, Object> entry : input.entrySet()) {
                if (!(entry.getKey() instanceof String) || !(entry.getValue() instanceof String)) {
                    throw new IllegalArgumentException("Kafka client properties must be strings");
                }
                String key = (String) entry.getKey();
                String value = (String) entry.getValue();
                validateSize(key, value);
                if (!isAllowed(key)) {
                    throw new IllegalArgumentException("Kafka client property is not allowed: " + key);
                }
                totalLength += key.length() + value.length();
                result.put(key, value);
            }
        }
        if (totalLength > MAX_TOTAL_LENGTH) {
            throw new IllegalArgumentException("Kafka client properties are too large");
        }

        // These values are controlled by the server so a caller cannot remove
        // the request deadline or enable unbounded retries.
        result.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        result.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
        result.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, "org.apache.kafka.common.serialization.StringDeserializer");
        result.put("request.timeout.ms", String.valueOf(timeoutMs));
        result.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, String.valueOf(timeoutMs));
        result.put("socket.connection.setup.timeout.ms", String.valueOf(timeoutMs));
        result.put("socket.connection.setup.timeout.max.ms", String.valueOf(timeoutMs));
        result.put("reconnect.backoff.max.ms", String.valueOf(timeoutMs));
        result.put("retries", "0");
        return result;
    }

    private static void validateSize(String key, String value) {
        if (key == null || key.isEmpty() || key.length() > MAX_KEY_LENGTH || value == null || value.length() > MAX_VALUE_LENGTH) {
            throw new IllegalArgumentException("Kafka client property is too large");
        }
    }

    private static boolean isAllowed(String key) {
        String normalized = key.toLowerCase(Locale.ROOT);
        if (normalized.endsWith(".class") || normalized.contains("callback")
                || normalized.contains("provider") || normalized.contains("login.module")
                || normalized.endsWith(".url")) {
            return false;
        }
        return "security.protocol".equals(normalized)
                || "sasl.mechanism".equals(normalized)
                || "sasl.jaas.config".equals(normalized)
                || "sasl.oauthbearer.scope".equals(normalized)
                || "sasl.oauthbearer.sub".equals(normalized)
                || "sasl.oauthbearer.client.id".equals(normalized)
                || "sasl.oauthbearer.client.secret".equals(normalized)
                || normalized.startsWith("sasl.oauthbearer.extensions.")
                || "sasl.kerberos.service.name".equals(normalized)
                || "sasl.kerberos.server.name".equals(normalized)
                || "sasl.kerberos.min.time.before.relogin".equals(normalized)
                || "sasl.kerberos.ticket.renew.window.factor".equals(normalized)
                || "sasl.kerberos.ticket.renew.jitter".equals(normalized)
                || normalized.startsWith("sasl.login.refresh.")
                || normalized.startsWith("ssl.")
                || "client.id".equals(normalized)
                || "request.timeout.ms".equals(normalized)
                || "default.api.timeout.ms".equals(normalized)
                || "socket.connection.setup.timeout.ms".equals(normalized)
                || "socket.connection.setup.timeout.max.ms".equals(normalized)
                || "reconnect.backoff.max.ms".equals(normalized)
                || "retries".equals(normalized);
    }
}
