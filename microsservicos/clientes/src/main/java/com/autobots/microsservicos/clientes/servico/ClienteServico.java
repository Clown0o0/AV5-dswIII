package com.autobots.microsservicos.clientes.servico;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.autobots.microsservicos.clientes.dto.ClienteDTO;
import com.autobots.microsservicos.clientes.dto.EmpresaClientesDTO;
import com.autobots.microsservicos.comum.automanager.AutomanagerApi;
import com.autobots.microsservicos.comum.automanager.Hal;
import com.autobots.microsservicos.comum.dto.DocumentoDTO;
import com.autobots.microsservicos.comum.dto.EmailDTO;
import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;
import com.autobots.microsservicos.comum.dto.EnderecoDTO;
import com.autobots.microsservicos.comum.dto.TelefoneDTO;
import com.autobots.microsservicos.comum.dto.VeiculoDTO;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class ClienteServico {

    private static final String PERFIL_CLIENTE = "CLIENTE";

    private final AutomanagerApi automanager;

    public ClienteServico(AutomanagerApi automanager) {
        this.automanager = automanager;
    }

    public List<EmpresaClientesDTO> listar() {
        return automanager.empresas().stream().map(this::compor).collect(Collectors.toList());
    }

    public EmpresaClientesDTO daEmpresa(Long empresaId) {
        return compor(automanager.empresa(empresaId));
    }

    private EmpresaClientesDTO compor(JsonNode empresa) {
        EmpresaResumoDTO resumo = EmpresaResumoDTO.de(empresa);
        List<ClienteDTO> clientes = automanager.usuariosDaEmpresa(resumo.id()).stream()
                .filter(usuario -> Hal.textos(usuario, "perfis").contains(PERFIL_CLIENTE))
                .map(this::cliente)
                .collect(Collectors.toList());
        return new EmpresaClientesDTO(resumo, clientes);
    }

    private ClienteDTO cliente(JsonNode usuario) {
        Long id = Hal.id(usuario);
        List<VeiculoDTO> veiculos = automanager.veiculosDoUsuario(id).stream().map(VeiculoDTO::de)
                .collect(Collectors.toList());
        return new ClienteDTO(id, Hal.texto(usuario, "nome"), Hal.texto(usuario, "nomeSocial"),
                Hal.mapear(usuario.path("documentos"), DocumentoDTO::de),
                Hal.mapear(usuario.path("telefones"), TelefoneDTO::de),
                EnderecoDTO.de(usuario.path("endereco")),
                Hal.mapear(usuario.path("emails"), EmailDTO::de),
                veiculos);
    }
}
