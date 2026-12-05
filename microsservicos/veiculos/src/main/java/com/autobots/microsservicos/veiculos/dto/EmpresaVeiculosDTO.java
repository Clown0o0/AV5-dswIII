package com.autobots.microsservicos.veiculos.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;

public record EmpresaVeiculosDTO(EmpresaResumoDTO empresa, List<VeiculoAtendidoDTO> veiculos) {
}
