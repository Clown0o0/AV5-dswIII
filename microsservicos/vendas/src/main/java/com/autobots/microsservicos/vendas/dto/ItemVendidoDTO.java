package com.autobots.microsservicos.vendas.dto;

public record ItemVendidoDTO(String tipo, Long id, String nome, Double valor, Long vendaId, String identificacao,
        String dataVenda) {
}
