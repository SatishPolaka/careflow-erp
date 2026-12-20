package com.careflow.contract.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI contractOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("CareFlow ERP - Contract Service API")
                .version("1.0.0")
                .description("Contract Management module REST API"));
    }
}