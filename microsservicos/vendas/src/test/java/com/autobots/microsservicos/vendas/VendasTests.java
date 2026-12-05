package com.autobots.microsservicos.vendas;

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
class VendasTests extends TesteApi {

    private static final String MARCO = "?inicio=2026-03-01&fim=2026-03-31";

    @Override
    protected List<String> rotas() {
        return List.of("/itens-vendidos" + MARCO, "/itens-vendidos/empresa/1" + MARCO);
    }

    @Test
    void administradorListaItensVendidosNoPeriodoComLimitesInclusivos() throws Exception {
        responder("/empresas", admin, EMPRESAS);
        responder("/empresas/1/vendas", admin, VENDAS_EMPRESA_1);
        responder("/empresas/2/vendas", admin, VAZIO);
        chamarSemCredenciais("/itens-vendidos" + MARCO, admin).andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].empresa.id").value(1))
                .andExpect(jsonPath("$[0].inicio").value("01/03/2026 00:00"))
                .andExpect(jsonPath("$[0].fim").value("31/03/2026 23:59"))
                .andExpect(jsonPath("$[0].itens", hasSize(3)))
                .andExpect(jsonPath("$[0].itens[*].tipo", contains("MERCADORIA", "SERVICO", "SERVICO")))
                .andExpect(jsonPath("$[0].itens[*].vendaId", contains(1, 1, 2)))
                .andExpect(jsonPath("$[0].itens[*].dataVenda",
                        contains("01/03/2026 00:00", "01/03/2026 00:00", "31/03/2026 23:59")))
                .andExpect(jsonPath("$[0].itens[0].id").value(1))
                .andExpect(jsonPath("$[0].itens[0].nome").value("Pastilha de freio dianteira"))
                .andExpect(jsonPath("$[0].itens[0].valor").value(189.9))
                .andExpect(jsonPath("$[0].itens[0].identificacao").value("VND-1"))
                .andExpect(jsonPath("$[0].itens[2].identificacao").value("VND-2"))
                .andExpect(jsonPath("$[1].itens", hasSize(0)));
        automanager.verify();
    }

    @Test
    void gerenteListaItensDeUmaEmpresaEmUmUnicoDia() throws Exception {
        responder("/empresas/1", gerente, EMPRESA_1);
        responder("/empresas/1/vendas", gerente, VENDAS_EMPRESA_1);
        chamar("/itens-vendidos/empresa/1?inicio=2026-04-01&fim=2026-04-01", gerente).andExpect(status().isOk())
                .andExpect(jsonPath("$.inicio").value("01/04/2026 00:00"))
                .andExpect(jsonPath("$.fim").value("01/04/2026 23:59"))
                .andExpect(jsonPath("$.itens", hasSize(1)))
                .andExpect(jsonPath("$.itens[0].tipo").value("MERCADORIA"))
                .andExpect(jsonPath("$.itens[0].vendaId").value(3))
                .andExpect(jsonPath("$.itens[0].dataVenda").value("01/04/2026 00:00"));
        automanager.verify();
    }

    @Test
    void periodoComDataInvalidaRetorna400SemConsultarOAutomanager() throws Exception {
        chamar("/itens-vendidos?inicio=2026-02-30&fim=31/03/2026", admin).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem").exists())
                .andExpect(jsonPath("$.campos.inicio").exists())
                .andExpect(jsonPath("$.campos.fim").exists());
        automanager.verify();
    }

    @Test
    void inicioPosteriorAoFimRetorna400() throws Exception {
        chamar("/itens-vendidos/empresa/1?inicio=2026-04-01&fim=2026-03-31", gerente)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.inicio").exists());
        automanager.verify();
    }

    @Test
    void periodoAusenteRetorna400() throws Exception {
        chamar("/itens-vendidos?inicio=2026-03-01", admin).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.fim").exists());
        automanager.verify();
    }

    @Test
    void empresaInexistenteRetorna404DoAutomanager() throws Exception {
        falhar("/empresas/99", HttpStatus.NOT_FOUND, "Empresa nao encontrada");
        chamar("/itens-vendidos/empresa/99" + MARCO, admin).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Empresa nao encontrada"));
        automanager.verify();
    }
}
