package com.example.docflow.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springdoc.core.models.GroupedOpenApi;

@Configuration
@OpenAPIDefinition(info = @Info(title = "Dynamic Document Workflow API", version = "1.0",
        description = "REST API for the document workflow system"))
public class OpenApiConfig {

    @Bean
    public GroupedOpenApi docflowOpenApi() {
        return GroupedOpenApi.builder()
                .group("docflow")
                .pathsToMatch("/api/**")
                .build();
    }
}
