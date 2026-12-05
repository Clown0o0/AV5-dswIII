package com.autobots.microsservicos.comum.openapi;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class ConfiguracaoOpenApi {

    public static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI openApi(@Value("${api.titulo}") String titulo, @Value("${api.descricao}") String descricao) {
        return new OpenAPI()
                .info(new Info().title(titulo).version("1.0").description(descricao
                        + ". Acesso: ADMINISTRADOR ou GERENTE, com o token JWT obtido em POST /login do AutoManager."))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA));
    }
}
