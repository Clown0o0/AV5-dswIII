package com.autobots.microsservicos.clientes;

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
class ClientesTests extends TesteApi {

    @Override
    protected List<String> rotas() {
        return List.of("/clientes", "/clientes/empresa/1");
    }

    @Test
    void administradorListaClientesAgrupadosPorEmpresaComDadosCompletos() throws Exception {
        responder("/empresas", admin, EMPRESAS);
        responder("/empresas/1/usuarios", admin, USUARIOS_EMPRESA_1);
        responder("/usuarios/4/veiculos", admin, VEICULOS_DOM_PEDRO);
        responder("/empresas/2/usuarios", admin, VAZIO);
        chamarSemCredenciais("/clientes", admin).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].empresa.id").value(1))
                .andExpect(jsonPath("$[0].empresa.razaoSocial").value("Oficina Central Ltda"))
                .andExpect(jsonPath("$[0].empresa.nomeFantasia").value("Oficina Central"))
                .andExpect(jsonPath("$[0].clientes", hasSize(1)))
                .andExpect(jsonPath("$[0].clientes[0].id").value(4))
                .andExpect(jsonPath("$[0].clientes[0].nome").value("Pedro de Alcantara"))
                .andExpect(jsonPath("$[0].clientes[0].nomeSocial").value("Dom Pedro"))
                .andExpect(jsonPath("$[0].clientes[0].documentos[*].tipo", contains("CPF", "RG")))
                .andExpect(jsonPath("$[0].clientes[0].documentos[0].dataEmissao").value("2000-09-07"))
                .andExpect(jsonPath("$[0].clientes[0].telefones[0].numero").value("999991822"))
                .andExpect(jsonPath("$[0].clientes[0].endereco.cidade").value("Rio de Janeiro"))
                .andExpect(jsonPath("$[0].clientes[0].emails[0].endereco").value("dom.pedro@imperio.br"))
                .andExpect(jsonPath("$[0].clientes[0].veiculos[0].placa").value("BRA2E19"))
                .andExpect(jsonPath("$[0].clientes[0]._links").doesNotExist())
                .andExpect(jsonPath("$[1].empresa.id").value(2))
                .andExpect(jsonPath("$[1].clientes", hasSize(0)));
        automanager.verify();
    }

    @Test
    void gerenteListaClientesDeUmaEmpresa() throws Exception {
        responder("/empresas/1", gerente, EMPRESA_1);
        responder("/empresas/1/usuarios", gerente, USUARIOS_EMPRESA_1);
        responder("/usuarios/4/veiculos", gerente, VEICULOS_DOM_PEDRO);
        chamarSemCredenciais("/clientes/empresa/1", gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$.empresa.nomeFantasia").value("Oficina Central"))
                .andExpect(jsonPath("$.clientes[*].nome", contains("Pedro de Alcantara")))
                .andExpect(jsonPath("$.clientes[0].veiculos[0].modelo").value("Jeep Compass"));
        automanager.verify();
    }

    @Test
    void empresaInexistenteRetorna404DoAutomanager() throws Exception {
        falhar("/empresas/99", HttpStatus.NOT_FOUND, "Empresa nao encontrada");
        chamar("/clientes/empresa/99", admin).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Empresa nao encontrada"))
                .andExpect(jsonPath("$.status").value(404));
        automanager.verify();
    }

    @Test
    void identificadorDeEmpresaInvalidoRetorna400() throws Exception {
        chamar("/clientes/empresa/abc", admin).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.empresaId").exists());
        automanager.verify();
    }

    @Test
    void automanagerForaDoArRetorna503() throws Exception {
        indisponivel("/empresas");
        chamar("/clientes", admin).andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.mensagem").value(INDISPONIVEL))
                .andExpect(jsonPath("$.status").value(503));
        automanager.verify();
    }
}
