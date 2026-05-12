package com.productmanagement.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI productManagementOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Product Management REST API")
                        .version("1.0.0")
                        .description("""
                                Product Management REST API developed using Spring Boot.

                                Features:
                                - Product CRUD Operations
                                - Validation Handling
                                - Exception Handling
                                - MySQL Database Integration
                                - Swagger API Documentation
                                - Layered Architecture
                                """)
                        .contact(new Contact()
                                .name("Karunya lingutla")
                                .email("karunyalingutla02@gmail.com"))
                        .license(new License()
                                .name("Apache 2.0 License")));
    }
}