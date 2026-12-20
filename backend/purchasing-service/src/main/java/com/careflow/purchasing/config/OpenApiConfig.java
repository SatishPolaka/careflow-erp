package com.careflow.purchasing.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI purchasingOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CareFlow ERP - Purchasing Service API")
                .version("1.0.0")
                .description("Purchasing Management module REST API"));
    }
}