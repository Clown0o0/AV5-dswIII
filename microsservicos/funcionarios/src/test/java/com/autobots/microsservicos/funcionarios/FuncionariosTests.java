package com.autobots.microsservicos.funcionarios;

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
class FuncionariosTests extends TesteApi {

    @Override
    protected List<String> rotas() {
        return List.of("/funcionarios", "/funcionarios/empresa/1");
    }

    @Test
    void administradorListaFuncionariosSemAdministradoresClientesOuFornecedores() throws Exception {
        responder("/empresas", admin, EMPRESAS);
        responder("/empresas/1/usuarios", admin, USUARIOS_EMPRESA_1);
        responder("/empresas/2/usuarios", admin, VAZIO);
        chamarSemCredenciais("/funcionarios", admin).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].empresa.razaoSocial").value("Oficina Central Ltda"))
                .andExpect(jsonPath("$[0].funcionarios[*].nome", contains("Rafael Torres", "Carla Mendes")))
                .andExpect(jsonPath("$[0].funcionarios[0].perfis", contains("GERENTE")))
                .andExpect(jsonPath("$[0].funcionarios[0].emails[0].endereco").value("rafael@oficina.com"))
                .andExpect(jsonPath("$[0].funcionarios[1].perfis", contains("VENDEDOR", "FUNCIONARIO")))
                .andExpect(jsonPath("$[0].funcionarios[1].documentos[0].numero").value("12345678900"))
                .andExpect(jsonPath("$[1].funcionarios", hasSize(0)));
        automanager.verify();
    }

    @Test
    void gerenteListaFuncionariosDeUmaEmpresa() throws Exception {
        responder("/empresas/1", gerente, EMPRESA_1);
        responder("/empresas/1/usuarios", gerente, USUARIOS_EMPRESA_1);
        chamarSemCredenciais("/funcionarios/empresa/1", gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$.empresa.id").value(1))
                .andExpect(jsonPath("$.funcionarios[*].id", contains(2, 3)));
        automanager.verify();
    }

    @Test
    void empresaInexistenteRetorna404DoAutomanager() throws Exception {
        falhar("/empresas/99", HttpStatus.NOT_FOUND, "Empresa nao encontrada");
        chamar("/funcionarios/empresa/99", gerente).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Empresa nao encontrada"));
        automanager.verify();
    }
}
