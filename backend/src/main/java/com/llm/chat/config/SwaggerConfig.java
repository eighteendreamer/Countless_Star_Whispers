package com.llm.chat.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI 配置
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("大模型会话平台 API")
                        .version("1.0.0")
                        .description("AI Chat Platform API - 支持多角色对话、会话管理、大模型调用")
                        .contact(new Contact()
                                .name("Development Team")
                                .url("https://github.com")
                        ));
    }
}
