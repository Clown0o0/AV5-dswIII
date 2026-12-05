package com.autobots.microsservicos.vendas.servico;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.autobots.microsservicos.comum.automanager.AutomanagerApi;
import com.autobots.microsservicos.comum.automanager.DatasAutomanager;
import com.autobots.microsservicos.comum.automanager.Hal;
import com.autobots.microsservicos.comum.dto.EmpresaResumoDTO;
import com.autobots.microsservicos.vendas.dto.EmpresaItensVendidosDTO;
import com.autobots.microsservicos.vendas.dto.ItemVendidoDTO;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class ItemVendidoServico {

    private final AutomanagerApi automanager;

    public ItemVendidoServico(AutomanagerApi automanager) {
        this.automanager = automanager;
    }

    public List<EmpresaItensVendidosDTO> listar(String inicio, String fim) {
        Periodo periodo = Periodo.de(inicio, fim);
        return automanager.empresas().stream().map(empresa -> compor(empresa, periodo)).collect(Collectors.toList());
    }

    public EmpresaItensVendidosDTO daEmpresa(Long empresaId, String inicio, String fim) {
        Periodo periodo = Periodo.de(inicio, fim);
        return compor(automanager.empresa(empresaId), periodo);
    }

    private EmpresaItensVendidosDTO compor(JsonNode empresa, Periodo periodo) {
        EmpresaResumoDTO resumo = EmpresaResumoDTO.de(empresa);
        List<VendaNoPeriodo> vendas = new ArrayList<>();
        for (JsonNode venda : automanager.vendasDaEmpresa(resumo.id())) {
            LocalDateTime momento = DatasAutomanager.dataHora(Hal.texto(venda, "cadastro"));
            if (periodo.contem(momento)) {
                vendas.add(new VendaNoPeriodo(momento, venda));
            }
        }
        List<ItemVendidoDTO> itens = vendas.stream()
                .sorted(Comparator.comparing(VendaNoPeriodo::momento)
                        .thenComparing(vendaNoPeriodo -> Hal.id(vendaNoPeriodo.venda()),
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .flatMap(vendaNoPeriodo -> itens(vendaNoPeriodo.venda()).stream())
                .collect(Collectors.toList());
        return new EmpresaItensVendidosDTO(resumo, periodo.inicioFormatado(), periodo.fimFormatado(), itens);
    }

    private static List<ItemVendidoDTO> itens(JsonNode venda) {
        List<ItemVendidoDTO> itens = new ArrayList<>();
        itens.addAll(Hal.mapear(venda.path("mercadorias"), item -> item("MERCADORIA", item, venda)));
        itens.addAll(Hal.mapear(venda.path("servicos"), item -> item("SERVICO", item, venda)));
        return itens;
    }

    private static ItemVendidoDTO item(String tipo, JsonNode item, JsonNode venda) {
        return new ItemVendidoDTO(tipo, Hal.id(item), Hal.texto(item, "nome"), Hal.decimal(item, "valor"),
                Hal.id(venda), Hal.texto(venda, "identificacao"), Hal.texto(venda, "cadastro"));
    }

    private record VendaNoPeriodo(LocalDateTime momento, JsonNode venda) {
    }
}
