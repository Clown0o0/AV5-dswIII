package com.autobots.microsservicos.catalogo.controle;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autobots.microsservicos.catalogo.dto.EmpresaCatalogoDTO;
import com.autobots.microsservicos.catalogo.servico.CatalogoServico;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/catalogo")
@Tag(name = "Catálogo", description = "Mercadorias e serviços de cada empresa")
public class CatalogoControle {

    private final CatalogoServico servico;

    public CatalogoControle(CatalogoServico servico) {
        this.servico = servico;
    }

    @GetMapping
    @Operation(summary = "Lista mercadorias e serviços agrupados por empresa")
    public List<EmpresaCatalogoDTO> listar() {
        return servico.listar();
    }

    @GetMapping("/empresa/{empresaId}")
    @Operation(summary = "Lista mercadorias e serviços de uma empresa")
    public EmpresaCatalogoDTO daEmpresa(@PathVariable Long empresaId) {
        return servico.daEmpresa(empresaId);
    }
}
