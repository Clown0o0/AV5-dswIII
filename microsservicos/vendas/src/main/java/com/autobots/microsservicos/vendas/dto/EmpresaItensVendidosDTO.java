package com.autobots.microsservicos.vendas.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;

public record EmpresaItensVendidosDTO(EmpresaResumoDTO empresa, String inicio, String fim,
        List<ItemVendidoDTO> itens) {
}
