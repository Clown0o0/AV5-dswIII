package com.autobots.microsservicos.veiculos.dto;

import java.util.List;

public record VeiculoAtendidoDTO(Long id, String tipo, String modelo, String placa, ProprietarioDTO proprietario,
        List<Long> vendas) {
}
