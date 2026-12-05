package com.autobots.microsservicos.comum.teste;

public final class RespostasAutomanager {

    public static final String EMPRESA_1 = """
            {"id":1,"razaoSocial":"Oficina Central Ltda","nomeFantasia":"Oficina Central",
             "telefones":[{"id":1,"ddd":"12","numero":"33224455"}],
             "endereco":{"id":1,"estado":"SP","cidade":"Sao Jose dos Campos","bairro":"Centro","rua":"Rua A","numero":"10","codigoPostal":"12200000","informacoesAdicionais":null},
             "cadastro":"10/01/2026 08:00","mercadorias":[],"servicos":[],
             "_links":{"self":{"href":"http://automanager.teste/empresas/1"}}}
            """;

    public static final String EMPRESA_2 = """
            {"id":2,"razaoSocial":"Pecas Sul Ltda","nomeFantasia":"Pecas Sul","telefones":[],"endereco":null,
             "cadastro":"11/01/2026 08:00","mercadorias":[],"servicos":[],
             "_links":{"self":{"href":"http://automanager.teste/empresas/2"}}}
            """;

    public static final String EMPRESAS = "{\"_embedded\":{\"empresas\":[" + EMPRESA_1 + "," + EMPRESA_2
            + "]},\"_links\":{\"self\":{\"href\":\"http://automanager.teste/empresas\"}}}";

    public static final String VAZIO = "{\"_links\":{\"self\":{\"href\":\"http://automanager.teste/vazio\"}}}";

    public static final String DOM_PEDRO = """
            {"id":4,"nome":"Pedro de Alcantara","nomeSocial":"Dom Pedro","perfis":["CLIENTE"],
             "telefones":[{"id":2,"ddd":"21","numero":"999991822"}],
             "endereco":{"id":2,"estado":"RJ","cidade":"Rio de Janeiro","bairro":"Sao Cristovao","rua":"Quinta da Boa Vista","numero":"1822","codigoPostal":"20940040","informacoesAdicionais":"Paco"},
             "documentos":[{"id":1,"tipo":"CPF","dataEmissao":"2000-09-07","numero":"18221822182"},
                           {"id":2,"tipo":"RG","dataEmissao":"2001-09-07","numero":"1822"}],
             "emails":[{"id":1,"endereco":"dom.pedro@imperio.br"}],
             "credenciais":[{"id":4,"nomeUsuario":"dom.pedro","senha":"imperador1822","inativo":false}],
             "mercadorias":[],
             "_links":{"self":{"href":"http://automanager.teste/usuarios/4"}}}
            """;

    public static final String USUARIOS_EMPRESA_1 = """
            {"_embedded":{"usuarios":[
             {"id":1,"nome":"Beatriz Nogueira","nomeSocial":null,"perfis":["ADMINISTRADOR"],"telefones":[],"endereco":null,
              "documentos":[],"emails":[],"credenciais":[{"id":1,"nomeUsuario":"admin","senha":"admin2026"}],"mercadorias":[]},
             {"id":2,"nome":"Rafael Torres","nomeSocial":null,"perfis":["GERENTE"],"telefones":[],"endereco":null,
              "documentos":[],"emails":[{"id":2,"endereco":"rafael@oficina.com"}],"credenciais":[{"id":2,"nomeUsuario":"gerente","senha":"gerente2026"}],"mercadorias":[]},
             {"id":3,"nome":"Carla Mendes","nomeSocial":null,"perfis":["VENDEDOR","FUNCIONARIO"],"telefones":[],"endereco":null,
              "documentos":[{"id":3,"tipo":"CPF","dataEmissao":"2010-05-20","numero":"12345678900"}],"emails":[],
              "credenciais":[{"id":3,"nomeUsuario":"carla.mendes","senha":"oficina2026"}],"mercadorias":[]},
            """ + DOM_PEDRO + """
             ,{"id":5,"nome":"Distribuidora Freios Brasil","nomeSocial":null,"perfis":["FORNECEDOR"],"telefones":[],"endereco":null,
              "documentos":[],"emails":[],"credenciais":[],"mercadorias":[]}
            ]},"_links":{"self":{"href":"http://automanager.teste/empresas/1/usuarios"}}}
            """;

    public static final String VEICULOS_DOM_PEDRO = """
            {"_embedded":{"veiculos":[{"id":1,"tipo":"SUV","modelo":"Jeep Compass","placa":"BRA2E19",
             "_links":{"proprietario":{"href":"http://automanager.teste/usuarios/4"}}}]}}
            """;

    public static final String MERCADORIA = """
            {"id":1,"validade":"2028-11-01","fabricao":"2025-11-01","cadastro":"10/01/2026 09:00",
             "nome":"Pastilha de freio dianteira","quantidade":40,"valor":189.9,"descricao":"Jogo com 4 pastilhas",
             "_links":{"self":{"href":"http://automanager.teste/mercadorias/1"},
                       "empresa":{"href":"http://automanager.teste/empresas/1"},
                       "fornecedor":{"href":"http://automanager.teste/usuarios/5"}}}
            """;

    public static final String SERVICO = """
            {"id":1,"nome":"Troca de pastilhas de freio","valor":120.0,"descricao":"Mao de obra",
             "cadastro":"10/01/2026 09:30","_links":{"self":{"href":"http://automanager.teste/servicos/1"}}}
            """;

    public static final String MERCADORIAS_EMPRESA_1 = "{\"_embedded\":{\"mercadorias\":[" + MERCADORIA + "]}}";

    public static final String SERVICOS_EMPRESA_1 = "{\"_embedded\":{\"servicos\":[" + SERVICO + "]}}";

    public static final String VENDAS_EMPRESA_1 = "{\"_embedded\":{\"vendas\":["
            + venda(2, "31/03/2026 23:59", "VND-2", "[]", "[" + SERVICO + "]", 1)
            + "," + venda(1, "01/03/2026 00:00", "VND-1", "[" + MERCADORIA + "]", "[" + SERVICO + "]", 1)
            + "," + venda(3, "01/04/2026 00:00", "VND-3", "[" + MERCADORIA + "]", "[]", 2)
            + "," + venda(4, "28/02/2026 23:59", "VND-4", "[]", "[" + SERVICO + "]", null)
            + "," + venda(5, "15/04/2026 10:00", "VND-5", "[]", "[" + SERVICO + "]", 3)
            + "]}}";

    private RespostasAutomanager() {
    }

    public static String veiculo(long id, String placa, long proprietarioId) {
        return "{\"id\":" + id + ",\"tipo\":\"SEDAN\",\"modelo\":\"Modelo " + id + "\",\"placa\":\"" + placa
                + "\",\"_links\":{\"self\":{\"href\":\"http://automanager.teste/veiculos/" + id
                + "\"},\"proprietario\":{\"href\":\"http://automanager.teste/usuarios/" + proprietarioId + "\"}}}";
    }

    private static String venda(long id, String cadastro, String identificacao, String mercadorias, String servicos,
            Integer veiculoId) {
        String veiculo = veiculoId == null ? ""
                : ",\"veiculo\":{\"href\":\"http://automanager.teste/veiculos/" + veiculoId + "\"}";
        return "{\"id\":" + id + ",\"cadastro\":\"" + cadastro + "\",\"identificacao\":\"" + identificacao
                + "\",\"mercadorias\":" + mercadorias + ",\"servicos\":" + servicos
                + ",\"_links\":{\"self\":{\"href\":\"http://automanager.teste/vendas/" + id + "\"},"
                + "\"cliente\":{\"href\":\"http://automanager.teste/usuarios/4\"},"
                + "\"funcionario\":{\"href\":\"http://automanager.teste/usuarios/3\"},"
                + "\"empresa\":{\"href\":\"http://automanager.teste/empresas/1\"}" + veiculo + "}}";
    }
}
