package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record EmailDTO(Long id, String endereco) {

    public static EmailDTO de(JsonNode email) {
        return new EmailDTO(Hal.id(email), Hal.texto(email, "endereco"));
    }
}
