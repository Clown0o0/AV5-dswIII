package com.autobots.microsservicos.veiculos.controle;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.microsservicos.veiculos.dto.EmpresaVeiculosDTO;
import com.autobots.microsservicos.veiculos.servico.VeiculoAtendidoServico;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/veiculos-atendidos")
@Tag(name = "Veículos atendidos", description = "Veículos distintos presentes em ao menos uma venda da empresa")
public class VeiculoAtendidoControle {

    private final VeiculoAtendidoServico servico;

    public VeiculoAtendidoControle(VeiculoAtendidoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista os veículos atendidos agrupados por empresa")
    public List<EmpresaVeiculosDTO> listar() {
        return servico.listar();
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Lista os veículos atendidos por uma empresa")
    public EmpresaVeiculosDTO daEmpresa(@PathVariable Long empresaId) {
        return servico.daEmpresa(empresaId);
    }
}
