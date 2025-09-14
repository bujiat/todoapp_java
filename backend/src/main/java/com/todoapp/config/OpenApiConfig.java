package com.todoapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI/Swagger配置
 */
@Configuration
public class OpenApiConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Todo Application API")
                        .description("基于Spring Boot 3.0的待办事项管理API")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Todo App Team")
                                .email("contact@todoapp.com")
                                .url("https://todoapp.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8000")
                                .description("开发环境"),
                        new Server()
                                .url("https://api.todoapp.com")
                                .description("生产环境")
                ));
    }
}
