package com.xiaojukeji.know.streaming.km.security;

import org.junit.jupiter.api.Test;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManagementExposureSecurityTest {
    @Test
    void actuatorExposureIsRestrictedToHealthAndPrometheus() throws Exception {
        URL resource = Objects.requireNonNull(getClass().getClassLoader().getResource("application.yml"));
        String config = new String(Files.readAllBytes(Paths.get(resource.toURI())), StandardCharsets.UTF_8);

        assertTrue(config.contains("include: health,prometheus"));
        assertTrue(config.contains("show-details: never"));
        assertFalse(config.contains("include: '*'"));
    }
}
