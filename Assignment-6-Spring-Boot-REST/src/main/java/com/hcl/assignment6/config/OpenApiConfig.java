package com.hcl.assignment6.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI studentRestOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Student Record REST API")
                        .version("1.0.0")
                        .description("Assignment 6 — Spring Core, Spring Boot, Bean Validation, @ControllerAdvice, and OpenAPI documentation for managing student records.")
                        .contact(new Contact().name("HCL Training").email("training@hcl.edu")));
    }
}
