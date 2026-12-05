package com.autobots.microsservicos.funcionarios.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;

public record EmpresaFuncionariosDTO(EmpresaResumoDTO empresa, List<FuncionarioDTO> funcionarios) {
}
