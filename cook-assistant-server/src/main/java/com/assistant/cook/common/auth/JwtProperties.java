package com.assistant.cook.common.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;

/**
 * JWT 配置项,对应 application.yml 的 jwt 前缀。
 *
 * @param secret      HS256 签名密钥,要求至少 32 字节,生产环境走环境变量
 * @param expireHours token 有效期(小时)
 */
@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(String secret, long expireHours) {

    public JwtProperties {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalArgumentException("jwt.secret 必须至少 32 字节(HS256 要求)");
        }
    }
}
