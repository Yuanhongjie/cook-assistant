package com.assistant.cook.common.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 对象键生成测试:覆盖前缀与日期段、扩展名取用、空前缀与非法扩展名拒绝、唯一性。
 */
class StorageKeyUtilsTest {

    @Test
    void buildStartsWithPrefixAndDate() {
        String key = StorageKeyUtils.build("public", "jpg");
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        assertTrue(key.startsWith("public/" + today + "/"), "对象键应以给定前缀 + 当天日期开头,实际: " + key);
    }

    @Test
    void buildUsesGivenExtension() {
        String key = StorageKeyUtils.build("private", "png");
        assertTrue(key.startsWith("private/"), "应以给定 private 前缀开头");
        assertTrue(key.endsWith(".png"), "对象键应以给定扩展名结尾");
        assertTrue(key.matches("private/\\d{4}/\\d{2}/\\d{2}/[0-9a-f]{32}\\.png"),
                "键格式应为 前缀/yyyy/MM/dd/32位小写hex.扩展名,实际: " + key);
    }

    @Test
    void buildRejectsBlankPrefix() {
        assertThrows(IllegalArgumentException.class, () -> StorageKeyUtils.build(null, "jpg"),
                "null 前缀应被拒绝");
        assertThrows(IllegalArgumentException.class, () -> StorageKeyUtils.build(" ", "jpg"),
                "空白前缀应被拒绝");
    }

    @Test
    void buildRejectsIllegalExtension() {
        assertThrows(IllegalArgumentException.class, () -> StorageKeyUtils.build("public", "jpe g"),
                "含空格的扩展名应被拒绝");
        assertThrows(IllegalArgumentException.class, () -> StorageKeyUtils.build("public", ".exe"),
                "带点前缀的扩展名应被拒绝");
    }

    @Test
    void buildKeyIsUniqueTwice() {
        String first = StorageKeyUtils.build("public", "jpg");
        String second = StorageKeyUtils.build("public", "jpg");
        assertNotEquals(first, second, "同一天内连续两次生成的对象键应唯一");
    }
}
