package com.autobots.automanager.configuracao;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA = "bearerAuth";

    @Bean
    public OpenAPI configuracao() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoManager API")
                        .version("1.0.0")
                        .description("API REST da AutoBots para gestão de lojas de manutenção veicular e venda de autopeças: "
                                + "empresas, usuários, credenciais, veículos, mercadorias, serviços e vendas, com HATEOAS. "
                                + "Autentique-se em POST /login e use o token no botão Authorize."))
                .components(new Components().addSecuritySchemes(ESQUEMA, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA))
                .path("/login", new PathItem().post(login()));
    }

    private Operation login() {
        ObjectSchema corpo = new ObjectSchema();
        corpo.addProperties("nomeUsuario", new StringSchema().example("admin"));
        corpo.addProperties("senha", new StringSchema().example("admin2026"));
        corpo.setRequired(List.of("nomeUsuario", "senha"));
        return new Operation()
                .addTagsItem("autenticacao")
                .summary("Autentica o usuário e devolve o JWT no header Authorization")
                .security(List.of())
                .requestBody(new RequestBody().required(true)
                        .content(new Content().addMediaType("application/json", new MediaType().schema(corpo))))
                .responses(new ApiResponses()
                        .addApiResponse("200", new ApiResponse().description("Autenticado")
                                .addHeaderObject("Authorization", new Header()
                                        .description("Bearer <jwt>")
                                        .schema(new StringSchema())))
                        .addApiResponse("401", new ApiResponse().description("Usuário ou senha inválidos")));
    }
}
