package com.assistant.cook.config;

import com.assistant.cook.common.config.FileStorageProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件存储装配:显式注册 FileStorageProperties 并派生业务侧取值,存储相关配置注入统一入口;
 * 业务层只依赖派生值,不感知配置属性类。
 */
@Configuration
@EnableConfigurationProperties(FileStorageProperties.class)
public class FileStorageConfig {

    /**
     * @description 派生上传大小上限(字节)
     * @return 配置的 file.max-size 换算为字节数
     */
    @Bean
    public long fileMaxUploadBytes(FileStorageProperties properties) {
        return properties.maxSize().toBytes();
    }
}
