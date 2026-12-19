package com.careflow.customer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI careflowOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CareFlow ERP - Customer Service API")
                .version("1.0.0")
                .description("Customer Management module REST API"));
    }
}