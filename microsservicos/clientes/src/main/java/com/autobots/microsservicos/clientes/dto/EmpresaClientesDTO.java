package com.autobots.microsservicos.clientes.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;

public record EmpresaClientesDTO(EmpresaResumoDTO empresa, List<ClienteDTO> clientes) {
}
