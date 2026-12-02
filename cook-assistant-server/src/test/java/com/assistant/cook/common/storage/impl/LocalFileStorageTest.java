package com.assistant.cook.common.storage.impl;

import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.common.config.FileStorageProperties;
import com.assistant.cook.common.util.StorageKeyUtils;
import com.assistant.cook.enums.FileVisibilityEnums;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.util.unit.DataSize;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
/**
 * 本地磁盘存储实现测试:覆盖写入落盘、对象键冲突拒绝、路径穿越防护、URL 拼接、
 * 受保护下载目标与幂等删除,均为不起 Spring 的纯单测。
 */
class LocalFileStorageTest {
    @TempDir
    Path tempDir;
    /** 用当前测试专属临时目录构造被测对象;Local.root 为字符串,由实现侧解析为绝对路径 */
    private LocalFileStorage newStorage() {
        return new LocalFileStorage(new FileStorageProperties(
                new FileStorageProperties.Storage("local"),
                new FileStorageProperties.Local(tempDir.toString()),
                null,
                "http://localhost:8090/files/",
                DataSize.ofMegabytes(10)));
    }
    @Test
    void storeWritesFileUnderPublicDateDir() throws Exception {
        LocalFileStorage storage = newStorage();
        String key = StorageKeyUtils.build(FileVisibilityEnums.PUBLIC.keyPrefix(), "jpg");
        byte[] data = "fake-jpeg-bytes".getBytes(StandardCharsets.UTF_8);
        storage.store(key, new ByteArrayInputStream(data), data.length, "image/jpeg");
        Path stored = tempDir.resolve(key);
        assertTrue(Files.exists(stored), "对象键应写入本地根目录下对应路径: " + key);
        assertArrayEquals(data, Files.readAllBytes(stored), "落盘字节应与输入流内容一致");
    }
    @Test
    void storeRejectsExistingKey() {
        LocalFileStorage storage = newStorage();
        String key = "public/2026/12/02/aaaa.jpg";
        storage.store(key, new ByteArrayInputStream(new byte[]{1}), 1, "image/jpeg");
        BusinessException ex = assertThrows(BusinessException.class,
                () -> storage.store(key, new ByteArrayInputStream(new byte[]{2}), 1, "image/jpeg"),
                "同一对象键第二次写入应拒绝覆盖");
        assertEquals(80007, ex.getCode(), "冲突应抛 STORAGE_WRITE_FAILED(80007)");
    }
    @Test
    void storeRejectsTraversalKey() {
        LocalFileStorage storage = newStorage();
        assertThrows(IllegalArgumentException.class,
                () -> storage.store("../evil.jpg", new ByteArrayInputStream(new byte[]{1}), 1, "image/jpeg"),
                "含 .. 的穿越对象键应被拒绝");
        assertFalse(Files.exists(tempDir.getParent().resolve("evil.jpg")),
                "穿越目标位置不应产生任何文件");
    }
    @Test
    void publicUrlJoinsBaseUrlTrimmingTrailingSlash() {
        LocalFileStorage storage = newStorage();
        assertEquals("http://localhost:8090/files/public/a.jpg", storage.publicUrl("public/a.jpg"),
                "baseUrl 尾部斜杠应去除后再拼接,拼接点不出现双斜杠");
    }
    @Test
    void protectedDownloadReturnsXAccelTarget() {
        LocalFileStorage storage = newStorage();
        String key = "private/2026/12/02/abcd.jpg";
        DownloadTargetDTO target = storage.protectedDownload(key);
        assertEquals(DownloadTargetTypeEnums.X_ACCEL_REDIRECT, target.type(),
                "本地实现的受保护下载应走 X-Accel-Redirect");
        assertEquals("/_protected/private/2026/12/02/abcd.jpg", target.value(),
                "内部跳转路径应为 /_protected/ + 对象键");
    }
    @Test
    void deleteIsIdempotent() throws Exception {
        LocalFileStorage storage = newStorage();
        String key = "private/2026/12/02/abcd.jpg";
        storage.store(key, new ByteArrayInputStream(new byte[]{1}), 1, "image/jpeg");
        storage.delete(key);
        assertFalse(Files.exists(tempDir.resolve(key)), "删除后文件应不存在");
        assertDoesNotThrow(() -> storage.delete(key), "同一对象键重复删除应幂等不报错");
        assertDoesNotThrow(() -> storage.delete("public/never/stored.jpg"), "删除从未写入的对象键应幂等不报错");
    }
}
