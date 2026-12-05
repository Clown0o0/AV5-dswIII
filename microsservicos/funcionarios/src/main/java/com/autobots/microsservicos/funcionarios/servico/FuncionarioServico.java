package com.autobots.microsservicos.funcionarios.servico;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.autobots.microsservicos.comum.automanager.AutomanagerApi;
import com.autobots.microsservicos.comum.automanager.Hal;
import com.autobots.microsservicos.comum.dto.DocumentoDTO;
import com.autobots.microsservicos.comum.dto.EmailDTO;
import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;
import com.autobots.microsservicos.comum.dto.EnderecoDTO;
import com.autobots.microsservicos.comum.dto.TelefoneDTO;
import com.autobots.microsservicos.funcionarios.dto.EmpresaFuncionariosDTO;
import com.autobots.microsservicos.funcionarios.dto.FuncionarioDTO;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class FuncionarioServico {

    private static final Set<String> PERFIS_FUNCIONARIO = Set.of("FUNCIONARIO", "VENDEDOR", "GERENTE");
    private static final String PERFIL_ADMINISTRADOR = "ADMINISTRADOR";

    private final AutomanagerApi automanager;

    public FuncionarioServico(AutomanagerApi automanager) {
        this.automanager = automanager;
    }

    public List<EmpresaFuncionariosDTO> listar() {
        return automanager.empresas().stream().map(this::compor).collect(Collectors.toList());
    }

    public EmpresaFuncionariosDTO daEmpresa(Long empresaId) {
        return compor(automanager.empresa(empresaId));
    }

    private EmpresaFuncionariosDTO compor(JsonNode empresa) {
        EmpresaResumoDTO resumo = EmpresaResumoDTO.de(empresa);
        List<FuncionarioDTO> funcionarios = automanager.usuariosDaEmpresa(resumo.id()).stream()
                .filter(usuario -> funcionario(Hal.textos(usuario, "perfis")))
                .map(FuncionarioServico::converter)
                .collect(Collectors.toList());
        return new EmpresaFuncionariosDTO(resumo, funcionarios);
    }

    private static boolean funcionario(List<String> perfis) {
        return !perfis.contains(PERFIL_ADMINISTRADOR) && perfis.stream().anyMatch(PERFIS_FUNCIONARIO::contains);
    }

    private static FuncionarioDTO converter(JsonNode usuario) {
        return new FuncionarioDTO(Hal.id(usuario), Hal.texto(usuario, "nome"), Hal.texto(usuario, "nomeSocial"),
                Hal.textos(usuario, "perfis"),
                Hal.mapear(usuario.path("documentos"), DocumentoDTO::de),
                Hal.mapear(usuario.path("telefones"), TelefoneDTO::de),
                EnderecoDTO.de(usuario.path("endereco")),
                Hal.mapear(usuario.path("emails"), EmailDTO::de));
    }
}
