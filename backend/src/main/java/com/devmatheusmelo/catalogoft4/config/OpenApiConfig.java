package com.devmatheusmelo.catalogoft4.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BASIC_AUTH_SCHEME = "basicAuth";

    @Bean
    public OpenAPI ft4OpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("FT4 Representações - API de Catálogo B2B e Pré-Pedidos")
                        .description("API para catálogo de peças de bicicleta e envio de pré-pedidos de lojistas.")
                        .version("1.0.0")
                        .contact(new Contact().name("FT4 Representações")))
                .components(new Components()
                        .addSecuritySchemes(BASIC_AUTH_SCHEME, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("basic")
                                .description("Credenciais administrativas para rotas /api/admin/**")));
    }
}