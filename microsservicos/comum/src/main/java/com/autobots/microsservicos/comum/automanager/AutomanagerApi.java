package com.autobots.microsservicos.comum.automanager;

import java.io.IOException;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.autobots.microsservicos.comum.erro.ExcecaoApi;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.MissingNode;

@Component
public class AutomanagerApi {

    public static final String INDISPONIVEL = "AutoManager indisponível: não foi possível obter os dados";
    private static final List<HttpStatus> REPASSADOS = List.of(HttpStatus.UNAUTHORIZED, HttpStatus.FORBIDDEN,
            HttpStatus.NOT_FOUND);
    private static final MediaType HAL_JSON = MediaType.parseMediaType("application/hal+json");

    private final RestTemplate restTemplate;
    private final ObjectMapper mapeador;

    public AutomanagerApi(RestTemplate automanagerRestTemplate, ObjectMapper mapeador) {
        this.restTemplate = automanagerRestTemplate;
        this.mapeador = mapeador;
    }

    public List<JsonNode> empresas() {
        return Hal.embutidos(obter("/empresas"), "empresas");
    }

    public JsonNode empresa(Long empresaId) {
        return obter("/empresas/{id}", empresaId);
    }

    public List<JsonNode> usuariosDaEmpresa(Long empresaId) {
        return Hal.embutidos(obter("/empresas/{id}/usuarios", empresaId), "usuarios");
    }

    public List<JsonNode> veiculosDoUsuario(Long usuarioId) {
        return Hal.embutidos(obter("/usuarios/{id}/veiculos", usuarioId), "veiculos");
    }

    public List<JsonNode> mercadoriasDaEmpresa(Long empresaId) {
        return Hal.embutidos(obter("/empresas/{id}/mercadorias", empresaId), "mercadorias");
    }

    public List<JsonNode> servicosDaEmpresa(Long empresaId) {
        return Hal.embutidos(obter("/empresas/{id}/servicos", empresaId), "servicos");
    }

    public List<JsonNode> vendasDaEmpresa(Long empresaId) {
        return Hal.embutidos(obter("/empresas/{id}/vendas", empresaId), "vendas");
    }

    public JsonNode veiculo(Long veiculoId) {
        return obter("/veiculos/{id}", veiculoId);
    }

    public JsonNode usuario(Long usuarioId) {
        return obter("/usuarios/{id}", usuarioId);
    }

    public JsonNode obter(String caminho, Object... variaveis) {
        HttpHeaders cabecalhos = new HttpHeaders();
        cabecalhos.setAccept(List.of(HAL_JSON, MediaType.APPLICATION_JSON));
        String autorizacao = autorizacaoRecebida();
        if (autorizacao != null) {
            cabecalhos.set(HttpHeaders.AUTHORIZATION, autorizacao);
        }
        try {
            JsonNode corpo = restTemplate
                    .exchange(caminho, HttpMethod.GET, new HttpEntity<>(cabecalhos), JsonNode.class, variaveis)
                    .getBody();
            return corpo == null ? MissingNode.getInstance() : corpo;
        } catch (HttpStatusCodeException excecao) {
            throw traduzir(excecao);
        } catch (RestClientException excecao) {
            throw new ExcecaoApi(HttpStatus.SERVICE_UNAVAILABLE, INDISPONIVEL);
        }
    }

    private ExcecaoApi traduzir(HttpStatusCodeException excecao) {
        HttpStatus status = HttpStatus.resolve(excecao.getRawStatusCode());
        if (status == null || !REPASSADOS.contains(status)) {
            return new ExcecaoApi(HttpStatus.SERVICE_UNAVAILABLE, INDISPONIVEL);
        }
        return new ExcecaoApi(status, mensagem(excecao, status));
    }

    private String mensagem(HttpStatusCodeException excecao, HttpStatus status) {
        try {
            String mensagem = Hal.texto(mapeador.readTree(excecao.getResponseBodyAsByteArray()), "mensagem");
            if (mensagem != null && !mensagem.isBlank()) {
                return mensagem;
            }
        } catch (IOException ignorada) {
        }
        return status.getReasonPhrase();
    }

    private static String autorizacaoRecebida() {
        RequestAttributes atributos = RequestContextHolder.getRequestAttributes();
        if (!(atributos instanceof ServletRequestAttributes)) {
            return null;
        }
        HttpServletRequest requisicao = ((ServletRequestAttributes) atributos).getRequest();
        return requisicao.getHeader(HttpHeaders.AUTHORIZATION);
    }
}
