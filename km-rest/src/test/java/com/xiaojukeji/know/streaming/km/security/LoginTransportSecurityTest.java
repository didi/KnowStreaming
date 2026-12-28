package com.xiaojukeji.know.streaming.km.security;

import org.junit.jupiter.api.Test;

import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginTransportSecurityTest {
    @Test
    void plaintextLoginRequiresHttpsByDefault() throws Exception {
        URL resource = Objects.requireNonNull(getClass().getClassLoader().getResource("application.yml"));
        String config = new String(Files.readAllBytes(Paths.get(resource.toURI())), StandardCharsets.UTF_8);
        assertTrue(config.contains("require-https: true"));
        assertTrue(config.contains("forward-headers-strategy: framework"));
    }
}
