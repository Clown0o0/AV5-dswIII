package com.autobots.microsservicos.vendas.controle;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.microsservicos.vendas.dto.EmpresaItensVendidosDTO;
import com.autobots.microsservicos.vendas.servico.ItemVendidoServico;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/itens-vendidos")
@Tag(name = "Itens vendidos", description = "Mercadorias e serviços vendidos em um período, pela data da venda")
public class ItemVendidoControle {

    private final ItemVendidoServico servico;

    public ItemVendidoControle(ItemVendidoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista os itens vendidos no período, agrupados por empresa")
    public List<EmpresaItensVendidosDTO> listar(
            @Parameter(description = "Primeiro dia (yyyy-MM-dd), a partir de 00:00") @RequestParam String inicio,
            @Parameter(description = "Último dia (yyyy-MM-dd), até 23:59") @RequestParam String fim) {
        return servico.listar(inicio, fim);
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Lista os itens vendidos por uma empresa no período")
    public EmpresaItensVendidosDTO daEmpresa(@PathVariable Long empresaId,
            @Parameter(description = "Primeiro dia (yyyy-MM-dd), a partir de 00:00") @RequestParam String inicio,
            @Parameter(description = "Último dia (yyyy-MM-dd), até 23:59") @RequestParam String fim) {
        return servico.daEmpresa(empresaId, inicio, fim);
    }
}
