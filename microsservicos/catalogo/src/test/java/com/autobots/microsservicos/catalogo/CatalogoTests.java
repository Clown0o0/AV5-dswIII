package com.autobots.microsservicos.catalogo;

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
class CatalogoTests extends TesteApi {

    @Override
    protected List<String> rotas() {
        return List.of("/catalogo", "/catalogo/empresa/1");
    }

    @Test
    void administradorListaMercadoriasEServicosPorEmpresa() throws Exception {
        responder("/empresas", admin, EMPRESAS);
        responder("/empresas/1/mercadorias", admin, MERCADORIAS_EMPRESA_1);
        responder("/empresas/1/servicos", admin, SERVICOS_EMPRESA_1);
        responder("/empresas/2/mercadorias", admin, VAZIO);
        responder("/empresas/2/servicos", admin, VAZIO);
        chamarSemCredenciais("/catalogo", admin).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].empresa.nomeFantasia").value("Oficina Central"))
                .andExpect(jsonPath("$[0].mercadorias[0].id").value(1))
                .andExpect(jsonPath("$[0].mercadorias[0].nome").value("Pastilha de freio dianteira"))
                .andExpect(jsonPath("$[0].mercadorias[0].descricao").value("Jogo com 4 pastilhas"))
                .andExpect(jsonPath("$[0].mercadorias[0].valor").value(189.9))
                .andExpect(jsonPath("$[0].mercadorias[0].quantidade").value(40))
                .andExpect(jsonPath("$[0].mercadorias[0].fabricacao").value("2025-11-01"))
                .andExpect(jsonPath("$[0].mercadorias[0].validade").value("2028-11-01"))
                .andExpect(jsonPath("$[0].mercadorias[0].cadastro").value("10/01/2026 09:00"))
                .andExpect(jsonPath("$[0].mercadorias[0].fornecedorId").value(5))
                .andExpect(jsonPath("$[0].servicos[0].nome").value("Troca de pastilhas de freio"))
                .andExpect(jsonPath("$[0].servicos[0].valor").value(120.0))
                .andExpect(jsonPath("$[0].servicos[0].cadastro").value("10/01/2026 09:30"))
                .andExpect(jsonPath("$[1].mercadorias", hasSize(0)))
                .andExpect(jsonPath("$[1].servicos", hasSize(0)));
        automanager.verify();
    }

    @Test
    void gerenteConsultaCatalogoDeUmaEmpresa() throws Exception {
        responder("/empresas/1", gerente, EMPRESA_1);
        responder("/empresas/1/mercadorias", gerente, MERCADORIAS_EMPRESA_1);
        responder("/empresas/1/servicos", gerente, SERVICOS_EMPRESA_1);
        chamarSemCredenciais("/catalogo/empresa/1", gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$.empresa.id").value(1))
                .andExpect(jsonPath("$.mercadorias", hasSize(1)))
                .andExpect(jsonPath("$.servicos", hasSize(1)));
        automanager.verify();
    }

    @Test
    void empresaInexistenteRetorna404DoAutomanager() throws Exception {
        falhar("/empresas/99", HttpStatus.NOT_FOUND, "Empresa nao encontrada");
        chamar("/catalogo/empresa/99", admin).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
        automanager.verify();
    }
}
