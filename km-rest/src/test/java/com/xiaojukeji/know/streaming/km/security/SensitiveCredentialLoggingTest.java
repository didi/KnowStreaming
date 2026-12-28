package com.xiaojukeji.know.streaming.km.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;

class SensitiveCredentialLoggingTest {
    @Test
    void kafkaUserServiceDoesNotLogTokensOrCredentialProperties() throws Exception {
        String source = new String(Files.readAllBytes(Paths.get(
                "../km-core/src/main/java/com/xiaojukeji/know/streaming/km/core/service/kafkauser/impl/KafkaUserServiceImpl.java")),
                StandardCharsets.UTF_8);
        assertFalse(source.contains("token={}"));
        assertFalse(source.contains("credentialProps={}"));
        assertFalse(source.contains("itemParam}"));
        assertFalse(source.contains("param.toString()"));
    }
}
