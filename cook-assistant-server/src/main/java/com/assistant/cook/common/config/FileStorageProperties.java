package com.assistant.cook.common.config;

import com.assistant.cook.common.enums.StorageTypeEnums;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.unit.DataSize;

import java.time.Duration;

/**
 * 文件存储配置项,对应 application.yml 的 file 前缀;紧凑构造器启动期校验,缺项或非法值启动即失败。
 * 后端专属配置按 storage.type 条件校验:local 仅要求 local.root,minio 仅要求 minio 连接四要素。
 *
 * @param storage       存储后端配置(type 决定哪个 FileStorage 实现被条件装配为唯一 bean)
 * @param local         本地磁盘存储配置
 * @param minio         MinIO 对象存储配置
 * @param publicBaseUrl 公开文件直链基础 URL,可带尾部斜杠(拼接时去除)
 * @param maxSize       单文件大小上限,绑定 yml 的 10MB
 */
@ConfigurationProperties(prefix = "file")
public record FileStorageProperties(Storage storage, Local local, Minio minio, String publicBaseUrl, DataSize maxSize) {

    public FileStorageProperties {
        if (storage == null || storage.type() == null || storage.type().isBlank()) {
            throw new IllegalArgumentException("file.storage.type 不能为空");
        }
        // 复用 fromName 校验取值范围,未知类型拒绝启动(存储类型写错应在启动期暴露而非写入期)
        StorageTypeEnums type = StorageTypeEnums.fromName(storage.type());
        if (type == StorageTypeEnums.LOCAL && (local == null || local.root() == null || local.root().isBlank())) {
            throw new IllegalArgumentException("file.local.root 不能为空");
        }
        if (type == StorageTypeEnums.MINIO && (minio == null || isBlank(minio.endpoint())
                || isBlank(minio.accessKey()) || isBlank(minio.secretKey()) || isBlank(minio.bucket()))) {
            throw new IllegalArgumentException("file.minio.endpoint/access-key/secret-key/bucket 不能为空");
        }
        if (type == StorageTypeEnums.MINIO && (minio.presignExpiry() == null || minio.presignExpiry().isZero()
                || minio.presignExpiry().isNegative())) {
            throw new IllegalArgumentException("file.minio.presign-expiry 必须为正时长");
        }
        if (publicBaseUrl == null || publicBaseUrl.isBlank()) {
            throw new IllegalArgumentException("file.public-base-url 不能为空");
        }
        if (maxSize == null || maxSize.toBytes() <= 0) {
            throw new IllegalArgumentException("file.max-size 必须为正数");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /** 存储后端配置;type 决定哪个 FileStorage 实现被条件装配为唯一 bean */
    public record Storage(String type) {
    }

    /** 本地磁盘存储配置 */
    public record Local(String root) {
    }

    /** MinIO 对象存储配置;presignExpiry 为私有下载预签名 URL 有效期(如 10m) */
    public record Minio(String endpoint, String accessKey, String secretKey, String bucket, Duration presignExpiry) {
    }
}
