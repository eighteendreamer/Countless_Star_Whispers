package com.llm.chat.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web MVC 配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 配置静态资源映射
     * 将 /img/** 映射到项目根目录的 upload/img/ 目录
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录
        String projectRoot = System.getProperty("user.dir");
        String uploadPath = "file:" + projectRoot + File.separator + "upload" + File.separator + "img" + File.separator;
        
        // 映射上传的图片目录
        registry.addResourceHandler("/img/**")
                .addResourceLocations(uploadPath);
        
        System.out.println("静态资源映射配置: /img/** -> " + uploadPath);
    }
}
