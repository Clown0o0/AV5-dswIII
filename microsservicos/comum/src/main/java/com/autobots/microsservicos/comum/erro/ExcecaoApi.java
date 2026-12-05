package com.autobots.microsservicos.comum.erro;

import java.util.Map;

import org.springframework.http.HttpStatus;

public class ExcecaoApi extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> campos;

    public ExcecaoApi(HttpStatus status, String mensagem) {
        this(status, mensagem, null);
    }

    public ExcecaoApi(HttpStatus status, String mensagem, Map<String, String> campos) {
        super(mensagem);
        this.status = status;
        this.campos = campos;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public ErroRespostaDTO comoResposta() {
        return new ErroRespostaDTO(getMessage(), status.value(), campos);
    }
}
