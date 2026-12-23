package com.xiaojukeji.know.streaming.km.security;

import com.xiaojukeji.know.streaming.km.common.utils.CommonUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommonUtilsSecurityTest {
    @Test
    void randomStringKeepsTheExistingPrintableAsciiContract() {
        String value = CommonUtils.randomString(128);
        assertEquals(128, value.length());
        assertTrue(value.chars().allMatch(character -> character >= 33 && character <= 126));
    }
}
