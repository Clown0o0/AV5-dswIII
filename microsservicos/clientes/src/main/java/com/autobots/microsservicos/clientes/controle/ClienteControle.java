package com.autobots.microsservicos.clientes.controle;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.microsservicos.clientes.dto.EmpresaClientesDTO;
import com.autobots.microsservicos.clientes.servico.ClienteServico;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/clientes")
@Tag(name = "Clientes", description = "Clientes de cada empresa, com dados pessoais e veículos")
public class ClienteControle {

    private final ClienteServico servico;

    public ClienteControle(ClienteServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista os clientes agrupados por empresa")
    public List<EmpresaClientesDTO> listar() {
        return servico.listar();
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Lista os clientes de uma empresa")
    public EmpresaClientesDTO daEmpresa(@PathVariable Long empresaId) {
        return servico.daEmpresa(empresaId);
    }
}
