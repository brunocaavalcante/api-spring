package com.api.apispring.shared.infrastructure.security;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

/**
 * ============================================================
 * CONFIGURAÇÃO OPENAPI / SWAGGER — shared (transversal)
 * ============================================================
 * Define título, versão e o esquema de segurança JWT no Swagger UI.
 * O botão "Authorize" aceita o token Bearer para testar endpoints protegidos.
 *
 * Acesse: http://localhost:8081/swagger-ui/index.html
 * ============================================================
 */
@Configuration
@OpenAPIDefinition(info = @Info(
        title = "API Spring Boot — Clean Architecture",
        version = "1.0.0",
        description = "API RESTful com Spring Boot 3, Package by Feature, PostgreSQL e Keycloak JWT",
        contact = @Contact(name = "Seu Nome", email = "seu@email.com")
))
@SecurityScheme(
        name = "Bearer Authentication",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Cole o token JWT obtido do Keycloak (sem o prefixo 'Bearer ')"
)
public class OpenApiConfig {
    // Configuração declarativa via annotations
}
