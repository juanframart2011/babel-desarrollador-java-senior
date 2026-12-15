package com.babel.employee.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI (Swagger) metadata.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI employeeOpenApi(@Value("${spring.application.name}") String applicationName,
                                   @Value("${app.version:1.0.0}") String version) {
        return new OpenAPI().info(new Info()
                .title("Employee Service API")
                .description("REST API of the " + applicationName + " microservice to manage employees")
                .version(version)
                .license(new License().name("Private")));
    }
}
