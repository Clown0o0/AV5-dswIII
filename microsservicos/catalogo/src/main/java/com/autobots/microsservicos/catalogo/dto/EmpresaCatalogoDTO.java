package com.autobots.microsservicos.catalogo.dto;

import java.util.List;

import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;

public record EmpresaCatalogoDTO(EmpresaResumoDTO empresa, List<MercadoriaDTO> mercadorias,
        List<ServicoDTO> servicos) {
}
