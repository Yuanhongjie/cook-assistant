package com.assistant.cook.common.storage.impl;
import com.assistant.cook.common.config.FileStorageProperties;
import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.enums.StorageTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.dto.DownloadTargetDTO;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.util.unit.DataSize;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
/**
 * MinIO 存储实现纯单测(无 Spring 依赖,不起上下文):MinioClient 为外部边界,
 * 写入/删除用替身验证参数透传与异常翻译;预签名为 SDK 本地计算(无网络),用真实客户端验证 URL 形态。
 * 生产代码不携带测试专用构造器(编码规范 3.7),替身客户端由测试侧反射注入,
 * 与 FileServiceImplTest 反射替换 mapper 同一先例。
 */
class MinioFileStorageTest {
    private static final String BUCKET = "cook";
    private static final String PUBLIC_BASE_URL = "http://files.local/cook";
    private static final String ENDPOINT = "http://minio.local:9000";
    private final MinioClient client = mock(MinioClient.class);
    private final MinioFileStorage storage = newStorage(client);
    /**
     * 走生产配置构造创建被测对象(MinioClient.builder().build() 不发起网络连接,无副作用),
     * 再反射替换 client 字段为替身;bucket 与 publicBaseUrl 取自配置,无需替换。
     */
    private MinioFileStorage newStorage(MinioClient client) {
        FileStorageProperties properties = new FileStorageProperties(
                new FileStorageProperties.Storage("minio"),
                null,
                new FileStorageProperties.Minio(ENDPOINT, "test-ak", "test-sk", BUCKET, Duration.ofMinutes(10)),
                PUBLIC_BASE_URL,
                DataSize.ofMegabytes(10));
        MinioFileStorage storage = new MinioFileStorage(properties);
        ReflectionTestUtils.setField(storage, "client", client);
        return storage;
    }
    @Test
    void typeIsMinio() {
        assertEquals(StorageTypeEnums.MINIO, storage.type(), "存储类型应为 MINIO");
    }
    @Test
    void storePassesKeySizeAndContentTypeToClient() throws Exception {
        byte[] content = "fake-jpg".getBytes(StandardCharsets.UTF_8);
        storage.store("public/2026/12/02/a.jpg", new ByteArrayInputStream(content), content.length, "image/jpeg");
        ArgumentCaptor<PutObjectArgs> captor = ArgumentCaptor.forClass(PutObjectArgs.class);
        verify(client).putObject(captor.capture());
        PutObjectArgs args = captor.getValue();
        assertEquals(BUCKET, args.bucket(), "写入应落到配置 bucket");
        assertEquals("public/2026/12/02/a.jpg", args.object(), "对象键应原样作为对象名");
        assertEquals("image/jpeg", args.contentType(), "内容类型应透传为对象元数据");
    }
    @Test
    void storeFailureTranslatesTo80007() throws Exception {
        willThrow(new RuntimeException("模拟 MinIO 不可达")).given(client).putObject(any(PutObjectArgs.class));
        BusinessException ex = assertThrows(BusinessException.class,
                () -> storage.store("public/a.jpg", new ByteArrayInputStream(new byte[1]), 1, "image/jpeg"),
                "SDK 写入失败应翻译为 STORAGE_WRITE_FAILED");
        assertEquals(80007, ex.getCode(), "写入失败错误码应为 80007");
    }
    @Test
    void deletePassesKeyToClient() throws Exception {
        storage.delete("public/a.jpg");
        ArgumentCaptor<RemoveObjectArgs> captor = ArgumentCaptor.forClass(RemoveObjectArgs.class);
        verify(client).removeObject(captor.capture());
        assertEquals(BUCKET, captor.getValue().bucket(), "删除应落到配置 bucket");
        assertEquals("public/a.jpg", captor.getValue().object(), "删除对象名应与对象键一致");
    }
    @Test
    void deleteFailureTranslatesTo80007() throws Exception {
        willThrow(new RuntimeException("模拟 MinIO 不可达")).given(client).removeObject(any(RemoveObjectArgs.class));
        BusinessException ex = assertThrows(BusinessException.class, () -> storage.delete("public/a.jpg"),
                "SDK 删除失败应翻译为 STORAGE_WRITE_FAILED");
        assertEquals(80007, ex.getCode(), "删除失败错误码应为 80007");
    }
    @Test
    void publicUrlConcatenatesBaseAndKey() {
        assertEquals(PUBLIC_BASE_URL + "/public/a.jpg", storage.publicUrl("public/a.jpg"),
                "公开直链应为基础 URL + 对象键");
        MinioFileStorage trailingSlash = newStorage(client);
        ReflectionTestUtils.setField(trailingSlash, "publicBaseUrl", PUBLIC_BASE_URL + "/");
        assertEquals(PUBLIC_BASE_URL + "/public/a.jpg", trailingSlash.publicUrl("public/a.jpg"),
                "基础 URL 尾部斜杠应去除后拼接");
    }
    @Test
    void protectedDownloadReturnsPresignedRedirectUrl() {
        // 预签名是 SDK 本地签名计算,不发网络请求,真实客户端即可离线验证 URL 形态;
        // 必须显式设 region:未设时 SDK 会先向 bucket 发 GetBucketLocation 探测区域,离线环境会超时
        MinioClient regionAwareClient = MinioClient.builder()
                .endpoint(ENDPOINT).credentials("test-ak", "test-sk").region("us-east-1").build();
        DownloadTargetDTO target = newStorage(regionAwareClient).protectedDownload("private/a.jpg");
        assertEquals(DownloadTargetTypeEnums.REDIRECT, target.type(), "MinIO 私有下载应走 302 重定向");
        assertTrue(target.value().startsWith(ENDPOINT + "/" + BUCKET + "/private/a.jpg?"),
                "预签名 URL 应指向 endpoint/bucket/对象键: " + target.value());
        assertTrue(target.value().contains("X-Amz-Signature="), "预签名 URL 应携带签名参数");
    }
    @Test
    void protectedDownloadFailureTranslatesTo80007() throws Exception {
        given(client.getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class)))
                .willThrow(new RuntimeException("模拟签名失败"));
        BusinessException ex = assertThrows(BusinessException.class, () -> storage.protectedDownload("private/a.jpg"),
                "签名失败应翻译为 STORAGE_WRITE_FAILED");
        assertEquals(80007, ex.getCode(), "签名失败错误码应为 80007");
    }
}
