package com.xiaojukeji.know.streaming.km.rest.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SwaggerConfigSecurityTest {
    @Test
    void swaggerRequiresExplicitOptIn() {
        ConditionalOnProperty condition = SwaggerConfig.class.getAnnotation(ConditionalOnProperty.class);
        assertNotNull(condition);
        assertArrayEquals(new String[]{"security.swagger.enabled"}, condition.name());
        assertEquals("true", condition.havingValue());
        // matchIfMissing defaults to false, so omitted configuration keeps Swagger disabled.
        assertEquals(false, condition.matchIfMissing());
    }
}
