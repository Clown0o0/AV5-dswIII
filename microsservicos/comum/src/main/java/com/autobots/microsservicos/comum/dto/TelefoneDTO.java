package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record TelefoneDTO(Long id, String ddd, String numero) {

    public static TelefoneDTO de(JsonNode telefone) {
        return new TelefoneDTO(Hal.id(telefone), Hal.texto(telefone, "ddd"), Hal.texto(telefone, "numero"));
    }
}
