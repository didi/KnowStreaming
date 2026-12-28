package com.xiaojukeji.know.streaming.km.security;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.assertFalse;

class BrowserSecretRemovalTest {
    @Test
    void frontendDoesNotShipTheFormerSharedAesKeys() throws Exception {
        String login = new String(Files.readAllBytes(Paths.get(
                "../km-console/packages/layout-clusters-fe/src/pages/Login/login.tsx")), StandardCharsets.UTF_8);
        String users = new String(Files.readAllBytes(Paths.get(
                "../km-console/packages/layout-clusters-fe/src/pages/SecurityUsers/index.tsx")), StandardCharsets.UTF_8);
        String common = new String(Files.readAllBytes(Paths.get(
                "../km-console/packages/layout-clusters-fe/src/constants/common.ts")), StandardCharsets.UTF_8);
        assertFalse(login.contains("encryptAES") || login.contains("systemCipherKey"));
        assertFalse(users.contains("KnowStreamingKM$") || users.contains("encryptAES") || users.contains("decryptAES"));
        assertFalse(common.contains("Szjx2022@666666$"));
    }
}
