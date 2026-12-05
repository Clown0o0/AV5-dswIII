package com.autobots.microsservicos.comum.dto;

import com.autobots.microsservicos.comum.automanager.Hal;
import com.fasterxml.jackson.databind.JsonNode;

public record EmpresaResumoDTO(Long id, String razaoSocial, String nomeFantasia) {

    public static EmpresaResumoDTO de(JsonNode empresa) {
        return new EmpresaResumoDTO(Hal.id(empresa), Hal.texto(empresa, "razaoSocial"),
                Hal.texto(empresa, "nomeFantasia"));
    }
}
