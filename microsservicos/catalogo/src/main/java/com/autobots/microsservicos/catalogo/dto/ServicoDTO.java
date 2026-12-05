package com.autobots.microsservicos.catalogo.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record ServicoDTO(Long id, String nome, String descricao, Double valor, String cadastro) {

    public static ServicoDTO de(JsonNode servico) {
        return new ServicoDTO(Hal.id(servico), Hal.texto(servico, "nome"), Hal.texto(servico, "descricao"),
                Hal.decimal(servico, "valor"), Hal.texto(servico, "cadastro"));
    }
}
