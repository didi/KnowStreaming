package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.core.service.cluster.security.KafkaClientPropertiesSanitizer;
import org.junit.jupiter.api.Test;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KafkaClientPropertiesSanitizerTest {
    @Test
    void preservesAuthenticationAndForcesTimeouts() {
        Properties input = new Properties();
        input.setProperty("security.protocol", "SASL_SSL");
        input.setProperty("sasl.mechanism", "SCRAM-SHA-512");
        input.setProperty("sasl.jaas.config", "org.apache.kafka.common.security.scram.ScramLoginModule required;");
        input.setProperty("sasl.kerberos.service.name", "kafka");
        input.setProperty("request.timeout.ms", "600000");

        Properties output = KafkaClientPropertiesSanitizer.sanitize(input, "broker.example:9092", 5000);

        assertEquals("SASL_SSL", output.getProperty("security.protocol"));
        assertEquals("5000", output.getProperty("request.timeout.ms"));
        assertEquals("5000", output.getProperty("default.api.timeout.ms"));
        assertEquals("0", output.getProperty("retries"));
        assertEquals("kafka", output.getProperty("sasl.kerberos.service.name"));
    }

    @Test
    void rejectsClassLoadingAndCallbackSettings() {
        Properties input = new Properties();
        input.setProperty("sasl.login.callback.handler.class", "com.example.Attacker");

        assertThrows(IllegalArgumentException.class,
                () -> KafkaClientPropertiesSanitizer.sanitize(input, "broker.example:9092", 5000));
    }

    @Test
    void rejectsOAuthEndpointBecauseItWouldCreateAnUncontrolledEgressPath() {
        Properties input = new Properties();
        input.setProperty("sasl.oauthbearer.token.endpoint.url", "http://169.254.169.254/token");

        assertThrows(IllegalArgumentException.class,
                () -> KafkaClientPropertiesSanitizer.sanitize(input, "broker.example:9092", 5000));
    }
}
