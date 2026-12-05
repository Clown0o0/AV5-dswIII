package com.autobots.microsservicos.comum.erro;

import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErroRespostaDTO(String mensagem, int status, Map<String, String> campos) {

    public ErroRespostaDTO(String mensagem, int status) {
        this(mensagem, status, null);
    }
}
