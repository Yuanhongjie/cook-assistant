package com.assistant.cook.common.config;

import com.assistant.cook.common.auth.LoginInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * Web MVC 配置:默认全路径拦截鉴权,白名单放行无需登录的路径。
 * 新增公开接口时在此追加,而不是给接口加免登录注解,避免遗漏暴露。
 * 配置属性类统一由启动类的 @ConfigurationPropertiesScan 注册。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 无需登录的白名单:登录接口与字典只读查询 */
    private static final List<String> WHITELIST = List.of("/auth/**", "/dict/**");

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(WHITELIST);
    }
}
