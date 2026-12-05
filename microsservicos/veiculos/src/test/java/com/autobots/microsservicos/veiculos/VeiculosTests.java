package com.autobots.microsservicos.veiculos;

import static com.autobots.microsservicos.comum.teste.RespostasAutomanager.*;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;

import com.autobots.microsservicos.comum.teste.TesteApi;

@SpringBootTest
class VeiculosTests extends TesteApi {

    @Override
    protected List<String> rotas() {
        return List.of("/veiculos-atendidos", "/veiculos-atendidos/empresa/1");
    }

    @Test
    void administradorListaVeiculosDistintosEProprietarioNegadoOuInexistenteFicaNulo() throws Exception {
        responder("/empresas", admin, EMPRESAS);
        responder("/empresas/1/vendas", admin, VENDAS_EMPRESA_1);
        responder("/veiculos/1", admin, veiculo(1, "BRA2E19", 4));
        responder("/usuarios/4", admin, DOM_PEDRO);
        responder("/veiculos/2", admin, veiculo(2, "ABC1D23", 6));
        falhar("/usuarios/6", HttpStatus.FORBIDDEN, "Acesso negado");
        responder("/veiculos/3", admin, veiculo(3, "XYZ9K87", 7));
        falhar("/usuarios/7", HttpStatus.NOT_FOUND, "Usuario nao encontrado");
        responder("/empresas/2/vendas", admin, VAZIO);
        chamarSemCredenciais("/veiculos-atendidos", admin).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].empresa.id").value(1))
                .andExpect(jsonPath("$[0].veiculos", hasSize(3)))
                .andExpect(jsonPath("$[0].veiculos[*].placa", contains("BRA2E19", "ABC1D23", "XYZ9K87")))
                .andExpect(jsonPath("$[0].veiculos[0].tipo").value("SEDAN"))
                .andExpect(jsonPath("$[0].veiculos[0].modelo").value("Modelo 1"))
                .andExpect(jsonPath("$[0].veiculos[0].vendas", contains(2, 1)))
                .andExpect(jsonPath("$[0].veiculos[0].proprietario.id").value(4))
                .andExpect(jsonPath("$[0].veiculos[0].proprietario.nome").value("Pedro de Alcantara"))
                .andExpect(jsonPath("$[0].veiculos[1].vendas", contains(3)))
                .andExpect(jsonPath("$[0].veiculos[1].proprietario").value(nullValue()))
                .andExpect(jsonPath("$[0].veiculos[2].vendas", contains(5)))
                .andExpect(jsonPath("$[0].veiculos[2].proprietario").value(nullValue()))
                .andExpect(jsonPath("$[1].veiculos", hasSize(0)));
        automanager.verify();
    }

    @Test
    void gerenteListaVeiculosDeUmaEmpresa() throws Exception {
        responder("/empresas/1", gerente, EMPRESA_1);
        responder("/empresas/1/vendas", gerente, VENDAS_EMPRESA_1);
        responder("/veiculos/1", gerente, veiculo(1, "BRA2E19", 4));
        responder("/usuarios/4", gerente, DOM_PEDRO);
        responder("/veiculos/2", gerente, veiculo(2, "ABC1D23", 4));
        responder("/veiculos/3", gerente, veiculo(3, "XYZ9K87", 4));
        chamarSemCredenciais("/veiculos-atendidos/empresa/1", gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$.empresa.nomeFantasia").value("Oficina Central"))
                .andExpect(jsonPath("$.veiculos", hasSize(3)))
                .andExpect(jsonPath("$.veiculos[*].proprietario.nome",
                        contains("Pedro de Alcantara", "Pedro de Alcantara", "Pedro de Alcantara")));
        automanager.verify();
    }

    @Test
    void falhaDoAutomanagerAoBuscarVeiculoRetorna503() throws Exception {
        responder("/empresas/1", admin, EMPRESA_1);
        responder("/empresas/1/vendas", admin, VENDAS_EMPRESA_1);
        indisponivel("/veiculos/1");
        chamar("/veiculos-atendidos/empresa/1", admin).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
        automanager.verify();
    }

    @Test
    void empresaInexistenteRetorna404DoAutomanager() throws Exception {
        falhar("/empresas/99", HttpStatus.NOT_FOUND, "Empresa nao encontrada");
        chamar("/veiculos-atendidos/empresa/99", gerente).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Empresa nao encontrada"));
        automanager.verify();
    }
}
