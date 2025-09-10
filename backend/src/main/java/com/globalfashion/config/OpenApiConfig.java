package com.globalfashion.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Swagger/OpenAPI 配置
 * 
 * @author GlobalFashion
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .servers(List.of(
                        new Server().url("http://localhost:" + serverPort + contextPath).description("开发环境"),
                        new Server().url("https://api.globalfashion.com" + contextPath).description("生产环境")
                ))
                .info(new Info()
                        .title("全球服装鞋类独立站 API")
                        .description("全球服装鞋类独立站后端API接口文档")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("GlobalFashion Team")
                                .email("dev@globalfashion.com")
                                .url("https://www.globalfashion.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")));
    }
}