package com.autobots.automanager;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.autobots.automanager.repositorios.CredencialUsuarioSenhaRepositorio;
import com.jayway.jsonpath.JsonPath;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
        "jwt.secret=segredo-de-teste-da-suite-automatizada-sem-uso-real-0123456789abcdefghijklmnopqrstuvwxyz",
        "jwt.expiration=600000",
        "spring.datasource.url=jdbc:h2:mem:automanager;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=" })
class SegurancaTests {

    private static final AtomicInteger SEQUENCIA = new AtomicInteger(5000);

    @Autowired
    private MockMvc mvc;

    @Autowired
    private CredencialUsuarioSenhaRepositorio credenciais;

    @Value("${jwt.secret}")
    private String segredo;

    private static class Cenario {
        String admin;
        String empresa;
        String mercadoria;
        String cliente;
    }

    private String login(String nomeUsuario, String senha) throws Exception {
        return mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nomeUsuario\":\"" + nomeUsuario + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.AUTHORIZATION, startsWith("Bearer ")))
                .andReturn().getResponse().getHeader(HttpHeaders.AUTHORIZATION);
    }

    private ResultActions como(String token, MockHttpServletRequestBuilder requisicao) throws Exception {
        return mvc.perform(requisicao.header(HttpHeaders.AUTHORIZATION, token).accept(MediaTypes.HAL_JSON));
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder requisicao, String corpo) {
        return requisicao.contentType(MediaType.APPLICATION_JSON).content(corpo);
    }

    private String criar(String token, String rota, String corpo) throws Exception {
        String location = como(token, json(post(rota), corpo))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getHeader(HttpHeaders.LOCATION);
        return location.substring(location.lastIndexOf('/') + 1);
    }

    private String idUsuario(String nomeUsuario) {
        return credenciais.findByNomeUsuario(nomeUsuario).orElseThrow().getUsuarioId().toString();
    }

    private int numero() {
        return SEQUENCIA.incrementAndGet();
    }

    private String usuarioComLogin(String perfil, String nomeUsuario) {
        return "{\"nome\":\"Usuario Seg " + numero() + "\",\"perfis\":[\"" + perfil + "\"],"
                + "\"credenciais\":[{\"tipo\":\"usuarioSenha\",\"nomeUsuario\":\"" + nomeUsuario + "\",\"senha\":\"senha123\"}]}";
    }

    private String mercadoria(String empresa) {
        return "{\"nome\":\"Filtro de ar\",\"validade\":\"2035-01-01\",\"fabricao\":\"2026-01-10\",\"quantidade\":5,\"valor\":60.0,"
                + "\"empresaId\":" + empresa + "}";
    }

    private String venda(String empresa, String cliente, String funcionario, String mercadorias, String servicos) {
        return "{\"identificacao\":\"VND-SEG-" + numero() + "\",\"empresaId\":" + empresa + ",\"clienteId\":" + cliente
                + ",\"funcionarioId\":" + funcionario + ",\"mercadorias\":[" + mercadorias + "],\"servicos\":[" + servicos + "]}";
    }

    private Cenario cenario() throws Exception {
        Cenario c = new Cenario();
        c.admin = login("admin", "admin2026");
        c.empresa = criar(c.admin, "/empresas", "{\"razaoSocial\":\"Seguranca " + numero() + " Ltda\",\"nomeFantasia\":\"Oficina Segura\","
                + "\"telefones\":[{\"ddd\":\"12\",\"numero\":\"3900-3000\"}],"
                + "\"endereco\":{\"estado\":\"SP\",\"cidade\":\"Jacarei\",\"bairro\":\"Centro\",\"rua\":\"Rua C\",\"numero\":\"30\",\"codigoPostal\":\"12300-000\"}}");
        c.mercadoria = criar(c.admin, "/mercadorias", mercadoria(c.empresa));
        c.cliente = criar(c.admin, "/usuarios", "{\"nome\":\"Cliente Seg " + numero() + "\",\"perfis\":[\"CLIENTE\"]}");
        return c;
    }

    private String empresaDoUsuario(String token, String usuarioId) throws Exception {
        String corpo = como(token, get("/usuarios/" + usuarioId))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        String href = JsonPath.read(corpo, "$._links.empresa.href");
        return href.substring(href.indexOf("/empresas/"));
    }

    private void assertPerfis(String token, String... perfis) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8)))
                .build()
                .parseClaimsJws(token.substring("Bearer ".length()))
                .getBody();
        List<?> claim = claims.get("perfis", List.class);
        assertThat(claim, is(List.of(perfis)));
    }

    private String jwtAssinado(String chave, Date expiracao) {
        return "Bearer " + Jwts.builder()
                .setSubject("admin")
                .setIssuedAt(new Date(expiracao.getTime() - 60000))
                .setExpiration(expiracao)
                .signWith(Keys.hmacShaKeyFor(chave.getBytes(StandardCharsets.UTF_8)), SignatureAlgorithm.HS512)
                .compact();
    }

    @Test
    void loginComSucessoDevolveTokenUtilizavel() throws Exception {
        String token = login("admin", "admin2026");
        como(token, get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios[*].perfis[*]", hasItem("ADMINISTRADOR")));
    }

    @Test
    void loginComFalhaDevolve401() throws Exception {
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("{\"nomeUsuario\":\"admin\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().doesNotExist(HttpHeaders.AUTHORIZATION))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").value("Usuário ou senha inválidos"));
        mvc.perform(post("/login").contentType(MediaType.APPLICATION_JSON).content("{\"nomeUsuario\":\"ninguem\",\"senha\":\"qualquer1\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void semTokenOuComTokenInvalidoDevolve401() throws Exception {
        mvc.perform(get("/usuarios"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem").exists());
        como("Bearer abc.def.ghi", get("/usuarios"))
                .andExpect(status().isUnauthorized());
        como(jwtAssinado(segredo, new Date(System.currentTimeMillis() - 1000)), get("/usuarios"))
                .andExpect(status().isUnauthorized());
        como(jwtAssinado(segredo.toUpperCase() + "-outra-chave", new Date(System.currentTimeMillis() + 60000)), get("/usuarios"))
                .andExpect(status().isUnauthorized());
        como(jwtAssinado(segredo, new Date(System.currentTimeMillis() + 60000)), get("/usuarios"))
                .andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void vendedorSoCriaVendaComoEleMesmoEVeSoAsSuas() throws Exception {
        Cenario c = cenario();
        String carla = login("carla.mendes", "oficina2026");
        String carlaId = idUsuario("carla.mendes");

        como(carla, json(post("/vendas"), venda(c.empresa, c.cliente, idUsuario("gerente"), c.mercadoria, "")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
        String venda = criar(carla, "/vendas", venda(c.empresa, c.cliente, carlaId, c.mercadoria, ""));

        como(carla, get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vendas[*]._links.funcionario.href", everyItem(endsWith("/usuarios/" + carlaId))));
        como(carla, json(put("/vendas/" + venda), "{\"identificacao\":\"VND-SEG-X" + numero() + "\"}"))
                .andExpect(status().isForbidden());
        como(carla, delete("/vendas/" + venda))
                .andExpect(status().isForbidden());
        como(carla, get("/mercadorias"))
                .andExpect(status().isOk());
        como(carla, json(post("/mercadorias"), mercadoria(c.empresa)))
                .andExpect(status().isForbidden());

        String outro = "vend.seg" + numero();
        criar(c.admin, "/usuarios", usuarioComLogin("VENDEDOR", outro));
        como(login(outro, "senha123"), get("/vendas/" + venda))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorGerenciaSomenteClientes() throws Exception {
        Cenario c = cenario();
        String carla = login("carla.mendes", "oficina2026");

        criar(carla, "/usuarios", "{\"nome\":\"Cliente da Carla " + numero() + "\",\"perfis\":[\"CLIENTE\"]}");
        como(carla, json(post("/usuarios"), "{\"nome\":\"Quer ser gerente\",\"perfis\":[\"GERENTE\"]}"))
                .andExpect(status().isForbidden());
        como(carla, json(post("/usuarios"), "{\"nome\":\"Fornecedor da Carla\",\"perfis\":[\"FORNECEDOR\"]}"))
                .andExpect(status().isForbidden());
        como(carla, json(put("/usuarios/" + c.cliente), "{\"perfis\":[\"VENDEDOR\"]}"))
                .andExpect(status().isForbidden());
        como(carla, json(put("/usuarios/" + idUsuario("carla.mendes")), "{\"perfis\":[\"GERENTE\"]}"))
                .andExpect(status().isForbidden());
        como(carla, get("/usuarios/" + idUsuario("gerente")))
                .andExpect(status().isForbidden());
        como(carla, get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios[*].perfis[*]", everyItem(is("CLIENTE"))));
        como(carla, get("/empresas"))
                .andExpect(status().isForbidden());
    }

    @Test
    void clienteVeSomenteOProprioCadastroESuasVendas() throws Exception {
        String dom = login("dom.pedro", "imperador1822");
        String domId = idUsuario("dom.pedro");

        como(dom, get("/usuarios/" + domId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.perfis", hasItem("CLIENTE")));
        como(dom, get("/usuarios/" + domId + "/veiculos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.veiculos", hasSize(1)));
        como(dom, get("/usuarios"))
                .andExpect(jsonPath("$._embedded.usuarios", hasSize(1)));
        como(dom, get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vendas[*].identificacao", hasItem("VND-2026-0001")))
                .andExpect(jsonPath("$._embedded.vendas[*]._links.cliente.href", everyItem(endsWith("/usuarios/" + domId))));

        como(dom, get("/usuarios/" + idUsuario("carla.mendes")))
                .andExpect(status().isForbidden());
        como(dom, get("/usuarios/" + domId + "/credenciais"))
                .andExpect(status().isForbidden());
        como(dom, json(put("/usuarios/" + domId), "{\"perfis\":[\"ADMINISTRADOR\"]}"))
                .andExpect(status().isForbidden());
        como(dom, json(post("/usuarios"), "{\"nome\":\"Novo\",\"perfis\":[\"CLIENTE\"]}"))
                .andExpect(status().isForbidden());
        como(dom, get("/mercadorias"))
                .andExpect(status().isForbidden());
    }

    @Test
    void gerenteNaoTocaAdministrador() throws Exception {
        String gerente = login("gerente", "gerente2026");
        String adminId = idUsuario("admin");

        como(gerente, get("/usuarios/" + adminId))
                .andExpect(status().isForbidden());
        como(gerente, json(put("/usuarios/" + adminId), "{\"nome\":\"Trocado\"}"))
                .andExpect(status().isForbidden());
        como(gerente, delete("/usuarios/" + adminId))
                .andExpect(status().isForbidden());
        como(gerente, json(post("/usuarios"), "{\"nome\":\"Novo Admin\",\"perfis\":[\"ADMINISTRADOR\"]}"))
                .andExpect(status().isForbidden());
        como(gerente, json(put("/usuarios/" + idUsuario("gerente")), "{\"perfis\":[\"ADMINISTRADOR\"]}"))
                .andExpect(status().isForbidden());
        como(gerente, get("/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios[*].perfis[*]", not(hasItem("ADMINISTRADOR"))));
        criar(gerente, "/usuarios", "{\"nome\":\"Vendedor Novo " + numero() + "\",\"perfis\":[\"VENDEDOR\"]}");
        criar(gerente, "/usuarios", "{\"nome\":\"Fornecedor Novo " + numero() + "\",\"perfis\":[\"FORNECEDOR\",\"FUNCIONARIO\"]}");
    }

    @Test
    void tokenTrazOsPerfisDeAcessoNaClaimPerfis() throws Exception {
        assertPerfis(login("admin", "admin2026"), "ROLE_ADMINISTRADOR");
        assertPerfis(login("gerente", "gerente2026"), "ROLE_GERENTE");
        assertPerfis(login("carla.mendes", "oficina2026"), "ROLE_VENDEDOR");
        assertPerfis(login("dom.pedro", "imperador1822"), "ROLE_CLIENTE");
    }

    @Test
    void gerenteLeEmpresasSemVerAdministradoresEAdministradorContinuaUnicoAEscrever() throws Exception {
        String admin = login("admin", "admin2026");
        String gerente = login("gerente", "gerente2026");
        String empresa = empresaDoUsuario(admin, idUsuario("admin"));

        como(gerente, get("/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.empresas[*]._links.self.href", hasItem(endsWith(empresa))));
        como(gerente, get(empresa))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.servicos[0].cadastro").exists());
        como(gerente, get(empresa + "/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios[*].nome", hasItem("Rafael Torres")))
                .andExpect(jsonPath("$._embedded.usuarios[*].perfis[*]", not(hasItem("ADMINISTRADOR"))));
        como(admin, get(empresa + "/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.usuarios[*].perfis[*]", hasItem("ADMINISTRADOR")));
        como(gerente, get(empresa + "/mercadorias"))
                .andExpect(status().isOk());
        como(gerente, get(empresa + "/servicos"))
                .andExpect(status().isOk());
        como(gerente, get(empresa + "/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vendas[*].identificacao", hasItem("VND-2026-0001")));
        como(gerente, get("/empresas/999999"))
                .andExpect(status().isNotFound());

        como(gerente, json(post("/empresas"), "{\"razaoSocial\":\"Empresa do Gerente\"}"))
                .andExpect(status().isForbidden());
        como(gerente, json(put(empresa), "{\"nomeFantasia\":\"Trocado\"}"))
                .andExpect(status().isForbidden());
        como(gerente, json(post(empresa + "/usuarios"), "{\"nome\":\"Novo\",\"perfis\":[\"CLIENTE\"]}"))
                .andExpect(status().isForbidden());
        como(gerente, delete(empresa + "/usuarios/" + idUsuario("carla.mendes")))
                .andExpect(status().isForbidden());
        como(login("carla.mendes", "oficina2026"), get(empresa + "/usuarios"))
                .andExpect(status().isForbidden());
        como(login("dom.pedro", "imperador1822"), get("/empresas"))
                .andExpect(status().isForbidden());
    }

    @Test
    void gerenteGerenciaMercadoriasServicosEVendas() throws Exception {
        Cenario c = cenario();
        String gerente = login("gerente", "gerente2026");

        String mercadoria = criar(gerente, "/mercadorias", mercadoria(c.empresa));
        como(gerente, get("/mercadorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.mercadorias[*]._links.self.href", hasItem(endsWith("/mercadorias/" + mercadoria))));
        como(gerente, json(put("/mercadorias/" + mercadoria), "{\"quantidade\":7}"))
                .andExpect(status().isOk());

        String servico = criar(gerente, "/servicos", "{\"nome\":\"Alinhamento\",\"valor\":90.0,\"empresaId\":" + c.empresa + "}");
        como(gerente, get("/servicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.servicos[*]._links.self.href", hasItem(endsWith("/servicos/" + servico))));

        String venda = criar(gerente, "/vendas", venda(c.empresa, c.cliente, idUsuario("carla.mendes"), mercadoria, servico));
        como(gerente, get("/vendas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.vendas[*]._links.self.href", hasItem(endsWith("/vendas/" + venda))));
        como(gerente, json(put("/vendas/" + venda), "{\"identificacao\":\"VND-SEG-G" + numero() + "\"}"))
                .andExpect(status().isOk());
    }
}
