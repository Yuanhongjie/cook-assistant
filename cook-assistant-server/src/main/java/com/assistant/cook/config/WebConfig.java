package com.assistant.cook.config;

import com.assistant.cook.common.auth.LoginInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.List;

/**
 * Web MVC 配置:默认全路径拦截鉴权,白名单放行无需登录的路径。
 * 新增公开接口时在此追加,而不是给接口加免登录注解,避免遗漏暴露。
 * 配置属性类统一由启动类的 @ConfigurationPropertiesScan 注册。
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /** 无需登录的白名单:登录接口、字典只读查询、已发布菜谱公开浏览(首页瀑布流) */
    private static final List<String> WHITELIST = List.of("/auth/**", "/dict/**", "/recipe/page");

    /** 接口文档相关路径:仅在文档开关开启时并入白名单,生产关闭后这些路径仍走登录拦截 */
    private static final List<String> API_DOC_WHITELIST = List.of(
            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
            "/doc.html", "/webjars/**", "/favicon.ico");

    private final LoginInterceptor loginInterceptor;

    private final boolean apiDocsEnabled;

    public WebConfig(LoginInterceptor loginInterceptor,
                     @Value("${springdoc.api-docs.enabled:false}") boolean apiDocsEnabled) {
        this.loginInterceptor = loginInterceptor;
        this.apiDocsEnabled = apiDocsEnabled;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> excludePatterns = new ArrayList<>(WHITELIST);
        if (apiDocsEnabled) {
            excludePatterns.addAll(API_DOC_WHITELIST);
        }
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(excludePatterns);
    }
}
