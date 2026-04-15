package com.llm.chat.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置
 * 
 * 使用注解拦截器，只拦截带有 @SaCheckLogin 注解的方法
 */
@Configuration
@Slf4j
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 Sa-Token 注解拦截器
        // 使用 isAnnotation=true 确保只检查注解，不做默认的路由拦截
        registry.addInterceptor(new SaInterceptor(handle -> {
            // 什么都不做，只让注解生效
        }).isAnnotation(true))
                .addPathPatterns("/**");
        log.info("Sa-Token 注解拦截器配置成功（仅注解模式）");
    }
}


