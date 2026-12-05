package com.autobots.microsservicos.catalogo.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record MercadoriaDTO(Long id, String nome, String descricao, Double valor, Long quantidade, String fabricacao,
        String validade, String cadastro, Long fornecedorId) {

    public static MercadoriaDTO de(JsonNode mercadoria) {
        return new MercadoriaDTO(Hal.id(mercadoria), Hal.texto(mercadoria, "nome"), Hal.texto(mercadoria, "descricao"),
                Hal.decimal(mercadoria, "valor"), Hal.inteiro(mercadoria, "quantidade"),
                Hal.texto(mercadoria, "fabricao"), Hal.texto(mercadoria, "validade"),
                Hal.texto(mercadoria, "cadastro"), Hal.idDoLink(mercadoria, "fornecedor"));
    }
}
