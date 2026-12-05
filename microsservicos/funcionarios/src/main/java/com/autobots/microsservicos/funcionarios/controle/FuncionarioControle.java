package com.autobots.microsservicos.funcionarios.controle;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.microsservicos.funcionarios.dto.EmpresaFuncionariosDTO;
import com.autobots.microsservicos.funcionarios.servico.FuncionarioServico;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/funcionarios")
@Tag(name = "Funcionários", description = "Funcionários de cada empresa (FUNCIONARIO, VENDEDOR ou GERENTE)")
public class FuncionarioControle {

    private final FuncionarioServico servico;

    public FuncionarioControle(FuncionarioServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista os funcionários agrupados por empresa")
    public List<EmpresaFuncionariosDTO> listar() {
        return servico.listar();
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Lista os funcionários de uma empresa")
    public EmpresaFuncionariosDTO daEmpresa(@PathVariable Long empresaId) {
        return servico.daEmpresa(empresaId);
    }
}
