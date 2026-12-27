package com.majillo.backend.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/** Configuración explícita de la documentación OpenAPI de Majillo. */
@Configuration
@OpenAPIDefinition(
    info =
        @Info(
            title = "Majillo API",
            version = "1.0.0",
            description = "API REST versionada de la plataforma Majillo."))
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    description = "Access token JWT obtenido mediante el endpoint de login.")
public class OpenApiConfig {}
