package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record DocumentoDTO(Long id, String tipo, String numero, String dataEmissao) {

    public static DocumentoDTO de(JsonNode documento) {
        return new DocumentoDTO(Hal.id(documento), Hal.texto(documento, "tipo"), Hal.texto(documento, "numero"),
                Hal.texto(documento, "dataEmissao"));
    }
}
