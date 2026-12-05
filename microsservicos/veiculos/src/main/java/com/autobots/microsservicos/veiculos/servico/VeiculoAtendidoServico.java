package com.autobots.microsservicos.veiculos.servico;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.autobots.microsservicos.comum.automanager.AutomanagerApi;
import com.autobots.microsservicos.comum.automanager.Hal;
import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;
import com.autobots.microsservicos.comum.erro.ExcecaoApi;
import com.autobots.microsservicos.veiculos.dto.EmpresaVeiculosDTO;
import com.autobots.microsservicos.veiculos.dto.ProprietarioDTO;
import com.autobots.microsservicos.veiculos.dto.VeiculoAtendidoDTO;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class VeiculoAtendidoServico {

    private static final Set<HttpStatus> OMITIDOS = Set.of(HttpStatus.FORBIDDEN, HttpStatus.NOT_FOUND);

    private final AutomanagerApi automanager;

    public VeiculoAtendidoServico(AutomanagerApi automanager) {
        this.automanager = automanager;
    }

    public List<EmpresaVeiculosDTO> listar() {
        Map<Long, ProprietarioDTO> proprietarios = new HashMap<>();
        return automanager.empresas().stream().map(empresa -> compor(empresa, proprietarios))
                .collect(Collectors.toList());
    }

    public EmpresaVeiculosDTO daEmpresa(Long empresaId) {
        return compor(automanager.empresa(empresaId), new HashMap<>());
    }

    private EmpresaVeiculosDTO compor(JsonNode empresa, Map<Long, ProprietarioDTO> proprietarios) {
        EmpresaResumoDTO resumo = EmpresaResumoDTO.de(empresa);
        Map<Long, List<Long>> vendasPorVeiculo = new LinkedHashMap<>();
        for (JsonNode venda : automanager.vendasDaEmpresa(resumo.id())) {
            Long veiculoId = Hal.idDoLink(venda, "veiculo");
            if (veiculoId != null) {
                vendasPorVeiculo.computeIfAbsent(veiculoId, id -> new ArrayList<>()).add(Hal.id(venda));
            }
        }
        List<VeiculoAtendidoDTO> veiculos = vendasPorVeiculo.entrySet().stream()
                .map(entrada -> veiculo(entrada.getKey(), entrada.getValue(), proprietarios))
                .collect(Collectors.toList());
        return new EmpresaVeiculosDTO(resumo, veiculos);
    }

    private VeiculoAtendidoDTO veiculo(Long veiculoId, List<Long> vendas, Map<Long, ProprietarioDTO> proprietarios) {
        JsonNode veiculo = automanager.veiculo(veiculoId);
        Long proprietarioId = Hal.idDoLink(veiculo, "proprietario");
        ProprietarioDTO proprietario = proprietarioId == null ? null : proprietario(proprietarioId, proprietarios);
        return new VeiculoAtendidoDTO(veiculoId, Hal.texto(veiculo, "tipo"), Hal.texto(veiculo, "modelo"),
                Hal.texto(veiculo, "placa"), proprietario, vendas);
    }

    private ProprietarioDTO proprietario(Long id, Map<Long, ProprietarioDTO> proprietarios) {
        if (!proprietarios.containsKey(id)) {
            proprietarios.put(id, buscarProprietario(id));
        }
        return proprietarios.get(id);
    }

    private ProprietarioDTO buscarProprietario(Long id) {
        try {
            return new ProprietarioDTO(id, Hal.texto(automanager.usuario(id), "nome"));
        } catch (ExcecaoApi excecao) {
            if (OMITIDOS.contains(excecao.getStatus())) {
                return null;
            }
            throw excecao;
        }
    }
}
