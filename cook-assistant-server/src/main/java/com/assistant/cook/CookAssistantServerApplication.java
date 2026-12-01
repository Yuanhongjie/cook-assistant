package com.assistant.cook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Cook assistant server entry point.
 *
 * <p>自动扫描注册所有 @ConfigurationProperties 配置类,
 * 后续新增配置类(如 ai、wechat 前缀)无需任何手动注册。</p>
 */
@SpringBootApplication
@ConfigurationPropertiesScan("com.assistant.cook")
public class CookAssistantServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CookAssistantServerApplication.class, args);
    }
}
