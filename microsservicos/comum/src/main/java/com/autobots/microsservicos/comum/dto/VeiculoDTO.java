package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record VeiculoDTO(Long id, String tipo, String modelo, String placa) {

    public static VeiculoDTO de(JsonNode veiculo) {
        return new VeiculoDTO(Hal.id(veiculo), Hal.texto(veiculo, "tipo"), Hal.texto(veiculo, "modelo"),
                Hal.texto(veiculo, "placa"));
    }
}
