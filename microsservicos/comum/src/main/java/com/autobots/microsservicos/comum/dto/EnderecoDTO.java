package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record EnderecoDTO(Long id, String estado, String cidade, String bairro, String rua, String numero,
        String codigoPostal, String informacoesAdicionais) {

    public static EnderecoDTO de(JsonNode endereco) {
        if (endereco == null || !endereco.isObject()) {
            return null;
        }
        return new EnderecoDTO(Hal.id(endereco), Hal.texto(endereco, "estado"), Hal.texto(endereco, "cidade"),
                Hal.texto(endereco, "bairro"), Hal.texto(endereco, "rua"), Hal.texto(endereco, "numero"),
                Hal.texto(endereco, "codigoPostal"), Hal.texto(endereco, "informacoesAdicionais"));
    }
}
