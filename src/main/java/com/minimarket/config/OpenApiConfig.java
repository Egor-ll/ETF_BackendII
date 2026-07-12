package com.minimarket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Bean
    public OpenAPI customOpenAPI() {

        return new OpenAPI()

        .info(new Info()
                .title("API Minimarket Plus")
                .version("1.0.0")
                .description("""
                        API REST desarrollada con Spring Boot para la gestión del sistema Minimarket Plus.

                        Esta documentación permite consultar, probar y validar los endpoints disponibles
                        mediante Swagger UI, incluyendo autenticación mediante JWT Bearer.
                        """)
                .contact(new Contact()
                        .name("Equipo de Desarrollo")
                        .email("equipo@minimarket.cl"))
                .license(new License()
                        .name("Apache License 2.0")
                        .url("https://www.apache.org/licenses/LICENSE-2.0")))

        .servers(List.of(
                new Server()
                        .url("http://localhost:8080")
                        .description("Servidor de desarrollo")
        ))

        .addSecurityItem(
                new SecurityRequirement()
                        .addList(SECURITY_SCHEME_NAME)
        )

        .components(
                new Components()
                        .addSecuritySchemes(
                                SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Ingrese el token JWT obtenido desde el endpoint de autenticación.")
                        )
        );
    }
}