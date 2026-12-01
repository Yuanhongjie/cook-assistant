package com.assistant.cook.util;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 业务编码工具测试:覆盖归一化规则(去空格、跳过空段、去重保序)与逗号拆分。
 */
class CodeUtilsTest {

    @Test
    void normalizeShouldTrimSkipEmptyAndDistinctKeepOrder() {
        List<String> result = CodeUtils.normalize(Arrays.asList(" b ", null, "", "a", "b", "a"));

        assertEquals(List.of("b", "a"), result);
    }

    @Test
    void normalizeShouldReturnEmptyListForNullOrAllEmpty() {
        assertTrue(CodeUtils.normalize(null).isEmpty());
        assertTrue(CodeUtils.normalize(Arrays.asList(" ", "")).isEmpty());
    }

    @Test
    void splitShouldHandleSpacesBlanksAndDuplicates() {
        assertEquals(List.of("a", "b", "c"), CodeUtils.split(" a , b,,c,a"));
        assertTrue(CodeUtils.split(null).isEmpty());
        assertTrue(CodeUtils.split(" , ").isEmpty());
    }
}
