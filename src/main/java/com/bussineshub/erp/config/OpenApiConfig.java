package com.bussineshub.erp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI/Swagger para documentación de la API
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("Mi ERP Empresarial")
                        .version("2.0.0")
                        .description("API REST para sistema de gestión empresarial. " +
                                "Incluye gestión de productos, clientes, facturas y usuarios. " +
                                "\n\n**Cómo usar la autenticación:**\n" +
                                "1. Haz POST a /api/auth/login con tus credenciales\n" +
                                "2. Copia el token de la respuesta\n" +
                                "3. Haz clic en 'Authorize' y pega el token (sin 'Bearer')\n" +
                                "4. Ya puedes usar todos los endpoints protegidos")
                        .contact(new Contact()
                                .name("Maria Modrego Galeote")
                                .email("maariamoodrego@gmail.com")
                                .url("https://github.com/DevModrego"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .in(SecurityScheme.In.HEADER)
                                .description("Introduce el token JWT sin la palabra 'Bearer'")));
    }
}