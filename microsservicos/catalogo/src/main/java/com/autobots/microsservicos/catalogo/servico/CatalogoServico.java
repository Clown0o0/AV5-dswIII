package com.autobots.microsservicos.catalogo.servico;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.autobots.microsservicos.catalogo.dto.EmpresaCatalogoDTO;
import com.autobots.microsservicos.catalogo.dto.MercadoriaDTO;
import com.autobots.microsservicos.catalogo.dto.ServicoDTO;
import com.autobots.microsservicos.comum.automanager.AutomanagerApi;
import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class CatalogoServico {

    private final AutomanagerApi automanager;

    public CatalogoServico(AutomanagerApi automanager) {
        this.automanager = automanager;
    }

    public List<EmpresaCatalogoDTO> listar() {
        return automanager.empresas().stream().map(this::compor).collect(Collectors.toList());
    }

    public EmpresaCatalogoDTO daEmpresa(Long empresaId) {
        return compor(automanager.empresa(empresaId));
    }

    private EmpresaCatalogoDTO compor(JsonNode empresa) {
        EmpresaResumoDTO resumo = EmpresaResumoDTO.de(empresa);
        List<MercadoriaDTO> mercadorias = automanager.mercadoriasDaEmpresa(resumo.id()).stream()
                .map(MercadoriaDTO::de).collect(Collectors.toList());
        List<ServicoDTO> servicos = automanager.servicosDaEmpresa(resumo.id()).stream()
                .map(ServicoDTO::de).collect(Collectors.toList());
        return new EmpresaCatalogoDTO(resumo, mercadorias, servicos);
    }
}
