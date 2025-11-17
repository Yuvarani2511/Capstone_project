package com.example.demo.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "Network Ticketing App API",
        version = "1.0",
        description = "API documentation for Network Ticketing Application"
    )
)
public class SwaggerConfig {
    // Springdoc-openapi automatically configures Swagger UI at /swagger-ui.html or /swagger-ui/index.html
}
