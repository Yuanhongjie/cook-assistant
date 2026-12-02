package com.assistant.cook.common.storage.impl;

import com.assistant.cook.common.enums.DownloadTargetTypeEnums;
import com.assistant.cook.common.enums.StorageTypeEnums;
import com.assistant.cook.common.exception.BusinessException;
import com.assistant.cook.common.storage.FileStorage;
import com.assistant.cook.common.config.FileStorageProperties;
import com.assistant.cook.dto.DownloadTargetDTO;
import com.assistant.cook.errorcode.FileErrorCode;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.InputStream;

/**
 * MinIO 对象存储实现:对象键直通 bucket 内对象名,SDK 与签名细节只存在于本类。
 * 实现要点:写入按已知大小自动分片(SDK 语义);删除为幂等语义,对象不存在时 MinIO 不报错;
 * 私有下载目标是带有效期(可配,默认 10 分钟)的预签名 GET URL,由客户端浏览器直连 MinIO,字节流不进 Java。
 * 预签名的 bucket region 由 SDK 首次调用时自动探测并缓存(GetBucketLocation),无需显式配置。
 * 装配:file.storage.type=minio 时生效,任一时刻容器内只有配置选中的唯一 FileStorage 实现;
 * 公开直链仍由 file.public-base-url 拼接(bucket 需对 public/ 前缀授匿名只读,见部署文档)。
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "file.storage", name = "type", havingValue = StorageTypeEnums.MINIO_VALUE)
public class MinioFileStorage implements FileStorage {

    private final MinioClient client;

    private final String bucket;

    private final String publicBaseUrl;

    /** 预签名 URL 有效期(秒),来自 file.minio.presign-expiry 配置 */
    private final int presignExpirySeconds;

    public MinioFileStorage(FileStorageProperties properties) {
        this.client = MinioClient.builder()
                .endpoint(properties.minio().endpoint())
                .credentials(properties.minio().accessKey(), properties.minio().secretKey())
                .build();
        this.bucket = properties.minio().bucket();
        this.publicBaseUrl = properties.publicBaseUrl();
        this.presignExpirySeconds = (int) properties.minio().presignExpiry().getSeconds();
    }

    @Override
    public StorageTypeEnums type() {
        return StorageTypeEnums.MINIO;
    }

    @Override
    public void store(String key, InputStream in, long size, String contentType) {
        try {
            // objectSize 已知,partSize 传 -1 由 SDK 自动选择分片策略
            client.putObject(PutObjectArgs.builder().bucket(bucket).object(key)
                    .stream(in, size, -1).contentType(contentType).build());
        } catch (Exception e) {
            log.error("对象写入 MinIO 失败: key={}", key, e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED);
        }
    }

    @Override
    public void delete(String key) {
        try {
            client.removeObject(RemoveObjectArgs.builder().bucket(bucket).object(key).build());
        } catch (Exception e) {
            log.error("对象删除 MinIO 失败: key={}", key, e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "对象删除失败");
        }
    }

    @Override
    public String publicUrl(String key) {
        return publicBaseUrl.replaceAll("/+$", "") + "/" + key;
    }

    @Override
    public DownloadTargetDTO protectedDownload(String key) {
        try {
            String url = client.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder()
                    .method(Method.GET).bucket(bucket).object(key)
                    .expiry(presignExpirySeconds).build());
            return new DownloadTargetDTO(DownloadTargetTypeEnums.REDIRECT, url);
        } catch (Exception e) {
            log.error("MinIO 预签名 URL 生成失败: key={}", key, e);
            throw new BusinessException(FileErrorCode.STORAGE_WRITE_FAILED, "下载地址生成失败");
        }
    }
}
