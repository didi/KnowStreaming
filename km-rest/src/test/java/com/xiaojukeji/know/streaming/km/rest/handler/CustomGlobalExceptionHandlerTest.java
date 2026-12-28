package com.xiaojukeji.know.streaming.km.rest.handler;

import com.xiaojukeji.know.streaming.km.common.bean.entity.result.Result;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class CustomGlobalExceptionHandlerTest {
    @Test
    void genericExceptionDoesNotExposeInternalMessage() {
        Result<Void> result = new CustomGlobalExceptionHandler()
                .handleException(new IllegalStateException("database password=secret"));

        assertNotNull(result);
        assertFalse(result.getMessage().contains("database password=secret"));
    }
}
