package com.autobots.microsservicos.comum.teste;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.IOException;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.client.RestTemplate;

@AutoConfigureMockMvc
@TestPropertySource(properties = { "jwt.secret=" + TokensTeste.SEGREDO, "automanager.url=" + TesteApi.AUTOMANAGER })
public abstract class TesteApi {

    public static final String AUTOMANAGER = "http://automanager.teste";
    public static final String NAO_AUTENTICADO = "Autenticação necessária: informe um token JWT válido no header Authorization";
    public static final String ACESSO_NEGADO = "Acesso negado: o perfil do usuário não permite esta operação";
    public static final String INDISPONIVEL = "AutoManager indisponível: não foi possível obter os dados";
    private static final MediaType HAL_JSON = MediaType.parseMediaType("application/hal+json");

    protected final String admin = TokensTeste.token("admin", "ROLE_ADMINISTRADOR");
    protected final String gerente = TokensTeste.token("gerente", "ROLE_GERENTE");
    protected final String vendedor = TokensTeste.token("carla.mendes", "ROLE_VENDEDOR");
    protected final String cliente = TokensTeste.token("dom.pedro", "ROLE_CLIENTE");

    @Autowired
    protected MockMvc mvc;

    @Autowired
    private RestTemplate automanagerRestTemplate;

    protected MockRestServiceServer automanager;

    protected abstract List<String> rotas();

    @BeforeEach
    void prepararAutomanager() {
        automanager = MockRestServiceServer.bindTo(automanagerRestTemplate).build();
    }

    @Test
    void semTokenRetorna401() throws Exception {
        for (String rota : rotas()) {
            chamar(rota, null).andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.mensagem").value(NAO_AUTENTICADO))
                    .andExpect(jsonPath("$.status").value(401));
        }
        automanager.verify();
    }

    @Test
    void tokenInvalidoOuExpiradoRetorna401() throws Exception {
        List<String> invalidos = List.of("nao-e-um-jwt", TokensTeste.comOutroSegredo("admin", "ROLE_ADMINISTRADOR"),
                TokensTeste.expirado("admin", "ROLE_ADMINISTRADOR"),
                TokensTeste.comAlgoritmoHs256("admin", "ROLE_ADMINISTRADOR"));
        for (String rota : rotas()) {
            for (String token : invalidos) {
                chamar(rota, token).andExpect(status().isUnauthorized())
                        .andExpect(jsonPath("$.mensagem").value(NAO_AUTENTICADO));
            }
        }
        automanager.verify();
    }

    @Test
    void vendedorEClienteRecebem403() throws Exception {
        for (String rota : rotas()) {
            for (String token : List.of(vendedor, cliente)) {
                chamar(rota, token).andExpect(status().isForbidden())
                        .andExpect(jsonPath("$.mensagem").value(ACESSO_NEGADO))
                        .andExpect(jsonPath("$.status").value(403));
            }
        }
        automanager.verify();
    }

    @Test
    void documentacaoOpenApiEPublica() throws Exception {
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(content().string(containsString("bearerAuth")));
    }

    protected ResultActions chamar(String rota, String token) throws Exception {
        MockHttpServletRequestBuilder requisicao = get(rota);
        if (token != null) {
            requisicao.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        return mvc.perform(requisicao);
    }

    protected ResultActions chamarSemCredenciais(String rota, String token) throws Exception {
        return chamar(rota, token).andExpect(content().string(not(containsString("senha"))))
                .andExpect(content().string(not(containsString("credenciais"))))
                .andExpect(content().string(not(containsString("nomeUsuario"))))
                .andExpect(content().string(not(containsString("admin2026"))))
                .andExpect(content().string(not(containsString("gerente2026"))))
                .andExpect(content().string(not(containsString("oficina2026"))))
                .andExpect(content().string(not(containsString("imperador1822"))));
    }

    protected void responder(String caminho, String token, String json) {
        automanager.expect(requestTo(AUTOMANAGER + caminho)).andExpect(method(HttpMethod.GET))
                .andExpect(header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andRespond(withSuccess(json, HAL_JSON));
    }

    protected void falhar(String caminho, HttpStatus status, String mensagem) {
        automanager.expect(requestTo(AUTOMANAGER + caminho)).andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(status).contentType(MediaType.APPLICATION_JSON)
                        .body("{\"mensagem\":\"" + mensagem + "\",\"status\":" + status.value() + "}"));
    }

    protected void indisponivel(String caminho) {
        automanager.expect(requestTo(AUTOMANAGER + caminho)).andRespond(requisicao -> {
            throw new IOException("Conexão recusada");
        });
    }
}
