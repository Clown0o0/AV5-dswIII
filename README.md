# AutoManager — API AutoBots

[![CI](https://github.com/Clown0o0/AV5-dswIII/actions/workflows/ci.yml/badge.svg)](https://github.com/Clown0o0/AV5-dswIII/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-v17-ED8B00?style=flat&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-v2.6.3-6DB33F?style=flat&logo=springboot&logoColor=white)
![Spring HATEOAS](https://img.shields.io/badge/Spring%20HATEOAS-v1.4.1-6DB33F?style=flat&logo=spring&logoColor=white)
![Lombok](https://img.shields.io/badge/Lombok-v1.18.46-BC4521?style=flat)
![Maven](https://img.shields.io/badge/Maven-v3.8.4-C71A36?style=flat&logo=apachemaven&logoColor=white)
![MySQL Connector/J](https://img.shields.io/badge/MySQL%20Connector%2FJ-v8.0.28-4479A1?style=flat&logo=mysql&logoColor=white)
![springdoc-openapi](https://img.shields.io/badge/springdoc--openapi-v1.6.15-85EA2D?style=flat&logo=swagger&logoColor=black)
![Spring Security](https://img.shields.io/badge/Spring%20Security-v5.6.1-6DB33F?style=flat&logo=springsecurity&logoColor=white)
![JJWT](https://img.shields.io/badge/JJWT-v0.11.5-000000?style=flat&logo=jsonwebtokens&logoColor=white)

> API REST em **Spring Boot** da AutoBots para gestão de lojas de manutenção veicular e venda de autopeças: empresas, usuários (administradores, gerentes, vendedores, clientes, fornecedores e funcionários), credenciais, veículos, mercadorias, serviços e vendas, com autenticação **JWT** (Spring Security) e autorização por perfil, mais cinco **microsserviços** de relatórios que consomem o AutoManager (ATVV).

---

## Sumário

1. [Objetivo](#objetivo)
2. [Organização do código](#organização-do-código)
3. [Executando localmente](#executando-localmente)
4. [Segurança (JWT e perfis)](#segurança-jwt-e-perfis)
5. [Passo a passo de uso da API](#passo-a-passo-de-uso-da-api)
6. [Níveis de maturidade (RMM)](#níveis-de-maturidade-rmm)
7. [Rotas](#rotas)
8. [Links HATEOAS](#links-hateoas)
9. [Exemplo de requisição](#exemplo-de-requisição)
10. [Exemplo de resposta](#exemplo-de-resposta)
11. [Validações e erros](#validações-e-erros)
12. [Documentação (Swagger)](#documentação-swagger)
13. [Microsserviços (ATVV)](#microsserviços-atvv)
14. [Diagrama das entidades](#diagrama-das-entidades)
15. [Notas](#notas)
16. [Autor](#autor)

---

## Objetivo

Atividade ATVIII ("atualização de base"): implementar o novo diagrama de classes do AutoManager, com CRUD e HATEOAS para todas as entidades, seguindo as práticas de back-end vistas em aula:

- [x] Arquitetura em camadas (Controller → Service → Repository)
- [x] DTOs de entrada com Bean Validation, grupos de validação (`Criacao`/`Atualizacao`/`Vinculo`) e anotações customizadas (`@Placa`, `@DocumentoValido`, `@DonoUnico`)
- [x] Exceções customizadas tratadas em `@RestControllerAdvice`, com corpo de erro padronizado (`ErroRespostaDTO`)
- [x] Relacionamentos JPA/Hibernate do diagrama (empresa, usuário com vários perfis, credencial polimórfica, veículo, mercadoria, serviço e venda)
- [x] Os 4 níveis do Richardson Maturity Model (RMM), incluindo HATEOAS com Spring HATEOAS
- [x] Documentação OpenAPI com Swagger UI (springdoc-openapi)

Atividade ATVIV ("atualização de segurança"): autenticação e autorização com **Spring Security + JWT**:

- [x] Perfis de acesso `ADMINISTRADOR`, `GERENTE`, `VENDEDOR` e `CLIENTE` (Tabela 1 da atividade), mantendo os tipos `FORNECEDOR` e `FUNCIONARIO` da ATVIII
- [x] Senha da credencial usuário/senha gravada com hash **BCrypt** (nunca devolvida no JSON)
- [x] `POST /login` emite um **JWT HS512** (subject = nome de usuário, validade de 10 minutos) no header `Authorization`
- [x] Filtro que valida o `Bearer` em cada requisição, sessão **STATELESS**, CORS habilitado e CSRF desligado
- [x] Autorização por perfil com `@PreAuthorize` nos controles e regras por objeto (dono do cadastro, vendedor/cliente da venda) no `AutorizacaoService`
- [x] Respostas `401` e `403` no mesmo formato `ErroRespostaDTO`, e esquema Bearer JWT no Swagger (botão **Authorize**)

Atividade ATVV ("microsserviços"): cinco APIs independentes que consomem o AutoManager (veja [Microsserviços (ATVV)](#microsserviços-atvv)):

- [x] `clientes`, `funcionarios`, `catalogo`, `vendas` (itens vendidos por período) e `veiculos` (veículos atendidos), cada uma um Spring Boot próprio (portas 8081 a 8085), por empresa e de todas as empresas
- [x] Comunicação com o AutoManager por **RestTemplate**, repassando o token recebido
- [x] Cada microsserviço valida o JWT (mesmo `JWT_SECRET`) e libera só `ADMINISTRADOR` e `GERENTE`, com erros no formato `ErroRespostaDTO`
- [x] No AutoManager: claim `perfis` no token, `cadastro` no serviço e leitura de `/empresas` pelo gerente
- [x] Swagger em cada microsserviço e testes com MockMvc e `MockRestServiceServer`

## Organização do código

```
com.autobots.automanager
├── controles      # endpoints REST (@RestController + @Tag/@Operation)
├── service        # regras de negócio (@Service + @Validated)
├── repositorios   # acesso a dados (Spring Data JPA)
├── entidades      # modelos persistidos (estendem RepresentationModel)
├── enumeracoes    # PerfilUsuario, TipoDocumento, TipoVeiculo
├── dto            # objetos de entrada e ErroRespostaDTO
│   └── validacao  # grupos e anotações de validação customizadas
├── modelo         # AdicionadorLink* (HATEOAS) e *Atualizador (atualização parcial)
├── exception      # exceções customizadas e handler global
├── jwt            # GeradorJwt, AnalisadorJwt, ValidadorJwt e ProvedorJwt
├── filtros        # FiltroAutenticacao (POST /login) e FiltroAutorizacao (Bearer)
├── adaptadores    # UserDetailsImpl e UserDetailsServiceImpl sobre a credencial
└── configuracao   # Seguranca, CodificadorSenha (BCrypt), Acesso, RespostaErroSeguranca e OpenApiConfig
```

Os microsserviços da ATVV ficam em `microsservicos/`, um projeto Maven multi-módulo com Maven Wrapper próprio:

```
microsservicos
├── pom.xml          # pai: Spring Boot 2.6.3, Java 17, módulos abaixo
├── comum            # biblioteca: FiltroJwt e ConfiguracaoSeguranca, AutomanagerApi (RestTemplate),
│                    # Hal, ErroRespostaDTO/TratadorErros, ConfiguracaoOpenApi e DTOs compartilhados;
│                    # nos testes, TesteApi, TokensTeste e RespostasAutomanager (test-jar)
├── clientes         # :8081  /clientes
├── funcionarios     # :8082  /funcionarios
├── catalogo         # :8083  /catalogo
├── vendas           # :8084  /itens-vendidos
└── veiculos         # :8085  /veiculos-atendidos
```

Cada app tem `controle`, `servico` e `dto`, e sobe varrendo o pacote `com.autobots.microsservicos` (o dele e o do `comum`).

## Executando localmente

### Como funciona

- A API é uma aplicação Spring Boot que, ao subir, abre um servidor web na porta `8080`.
- Antes de chegar aos controles, cada requisição passa pelo **Spring Security**: só `POST /login` e o Swagger são públicos; as demais rotas exigem o header `Authorization: Bearer <jwt>` e são liberadas conforme o perfil do usuário (veja [Segurança](#segurança-jwt-e-perfis)).
- Cada requisição HTTP passa por três camadas. O **controle** recebe e valida o JSON, o **service** aplica as regras de negócio e o **repositório** (Spring Data JPA) conversa com o banco. A resposta volta em JSON com `_links` (HATEOAS) apontando para as próximas ações possíveis.
- O banco é o MySQL por padrão, ou o H2 em memória. As tabelas são recriadas a cada inicialização (`create-drop`), então os dados **não** ficam salvos de uma execução para a outra.
- Ao subir, a aplicação cadastra dados de exemplo (empresa, um usuário de cada perfil com login e senha, veículo, mercadoria, serviço e venda), para você já ter o que consultar.
- O segredo que assina os tokens **não fica no repositório**: ele vem da variável de ambiente `JWT_SECRET`, obrigatória (a aplicação não sobe sem ela).
- O Swagger UI, em `/swagger-ui/index.html`, permite testar todas as rotas pelo navegador.

### O que instalar antes

| Ferramenta | Para quê | Onde baixar | Como conferir |
| ---------- | -------- | ----------- | ------------- |
| **JDK 17 ou superior** | compilar e rodar a API | [adoptium.net](https://adoptium.net) (Temurin 17 LTS; no instalador do Windows, marque *Set JAVA_HOME variable*) | `java -version` deve mostrar 17 ou mais. O `JAVA_HOME` deve apontar para a pasta do JDK: `echo $env:JAVA_HOME` (PowerShell), `echo %JAVA_HOME%` (CMD) ou `echo $JAVA_HOME` (Linux/macOS) |
| **Git** | clonar o repositório | [git-scm.com](https://git-scm.com) | `git --version` |
| **OpenSSL** (opcional) | gerar o segredo do JWT | já vem no Git Bash (Windows) e na maioria dos Linux/macOS | `openssl version`. Sem ele, use o comando do PowerShell do passo 4 |
| **MySQL 8** | banco de dados padrão | [dev.mysql.com/downloads/mysql](https://dev.mysql.com/downloads/mysql/) | `mysql --version`. Anote o **usuário**, a **senha** e a **porta** (padrão `3306`) definidos na instalação |

> **Sem MySQL?** Ele pode ser trocado pelo H2 em memória, sem instalar nenhum banco (veja [Rodando sem MySQL (H2)](#rodando-sem-mysql-h2)).
>
> No Windows, o instalador do MySQL não coloca o `mysql` no PATH. Se `mysql --version` não for reconhecido, use o caminho completo: `& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" --version`.

**O que você NÃO precisa instalar:**

- **Maven**: o projeto traz o Maven Wrapper (`mvnw` no Linux/macOS, `mvnw.cmd` no Windows). Na primeira execução, ele baixa o Maven 3.8.4 e todas as dependências para a pasta `~/.m2`, por isso **a primeira execução precisa de internet** e pode levar alguns minutos. As seguintes são rápidas.
- **Node.js / npm**: o projeto não usa. O Swagger UI já vem dentro da aplicação.
- **IDE**: é opcional. Tudo roda pelo terminal.

### Passo a passo

Os comandos abaixo foram testados no Windows (PowerShell e CMD) e no Git Bash, com a mesma sintaxe do Linux/macOS.

**1) Clone o repositório e entre na pasta do projeto**

```bash
git clone https://github.com/Clown0o0/AV5-dswIII.git
cd AV5-dswIII/automanager
```

**2) Confira as versões**

```bash
java -version
git --version
mysql --version
```

O `mysql --version` só é necessário para quem vai usar o MySQL; quem for rodar com o [H2](#rodando-sem-mysql-h2) pode ignorar essa linha. Se `java -version` mostrar uma versão abaixo de 17, ou se o `mvnw` reclamar do `JAVA_HOME`, veja [Solução de problemas](#solução-de-problemas).

**3) Informe o usuário e a senha do seu MySQL** em `src/main/resources/application.properties` (dentro de `automanager`):

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/av3DW3?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=root
```

Troque `root`/`root` pelo usuário e pela senha do seu MySQL e, se ele não estiver na porta `3306`, troque a porta na URL. O banco `av3DW3` é criado automaticamente, e as tabelas são recriadas a cada inicialização (`ddl-auto=create-drop`).

> **Atenção:** o MySQL precisa estar **em execução antes** de subir a aplicação; caso contrário, ela falha com `Communications link failure`.
>
> - **Windows:** confira o serviço `MySQL80` (nome criado pelo instalador do MySQL 8.0) em `services.msc`, ou inicie com `net start MySQL80` num terminal aberto como administrador.
> - **Linux:** `sudo systemctl start mysql` (Debian/Ubuntu); no Fedora/RHEL, o serviço se chama `mysqld`.
> - **macOS:** pelo painel do MySQL nas Configurações do Sistema ou, se instalou pelo Homebrew, com `brew services start mysql`.
>
> Quem for usar o [H2](#rodando-sem-mysql-h2) pode pular este aviso.

**4) Defina o segredo do JWT (`JWT_SECRET`)**

A aplicação assina os tokens com HS512 e exige um segredo de **no mínimo 64 caracteres** na variável de ambiente `JWT_SECRET`. Gere um valor aleatório e defina a variável **no mesmo terminal** em que vai subir a aplicação (ela vale só para aquele terminal; ao abrir outro, defina de novo). Nunca grave esse valor no `application.properties` nem faça commit dele.

| Sistema | Comando |
| ------- | ------- |
| Linux / macOS / Git Bash | `export JWT_SECRET="$(openssl rand -base64 64 \| tr -d '\n')"` |
| Windows (PowerShell) | `$b = New-Object byte[] 64; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); $env:JWT_SECRET = [Convert]::ToBase64String($b)` |
| Windows (CMD) | gere o valor com `openssl rand -base64 64` (Git Bash) ou com o comando do PowerShell acima e cole numa linha só: `set JWT_SECRET=valorGeradoSemQuebrasDeLinha` |

Para conferir: `echo $JWT_SECRET` (Linux/macOS/Git Bash), `echo $env:JWT_SECRET` (PowerShell) ou `echo %JWT_SECRET%` (CMD). O `openssl rand -base64 64` gera 88 caracteres em duas linhas; o `tr -d '\n'` junta tudo numa linha.

**5) Suba a aplicação**

| Sistema | Comando (dentro de `automanager`) |
| ------- | --------------------------------- |
| Windows (PowerShell) | `.\mvnw.cmd spring-boot:run` |
| Windows (CMD) | `mvnw.cmd spring-boot:run` |
| Linux / macOS / Git Bash | `./mvnw spring-boot:run` |

No Linux/macOS, se aparecer `permission denied: ./mvnw`, rode `chmod +x mvnw` uma vez e repita.

Pela IDE, também dá para executar a classe `AutomanagerApplication`.

A aplicação está pronta quando aparecerem estas duas linhas:

```
... o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080 (http) with context path ''
... c.a.automanager.AutomanagerApplication   : Started AutomanagerApplication in 6.633 seconds (JVM running for 6.939)
```

Logo depois dessa mensagem, os dados de exemplo são gravados (aguarde um ou dois segundos antes do primeiro teste). Para parar a aplicação, use `Ctrl+C`.

**6) Faça login e teste com o curl**

Sem token, qualquer rota protegida responde `401`:

```bash
curl -i http://localhost:8080/empresas
# HTTP/1.1 401
# {"mensagem":"Autenticação necessária: informe um token JWT válido no header Authorization","status":401}
```

O login é um `POST /login` com `nomeUsuario` e `senha` (use um dos [usuários de exemplo](#usuários-de-exemplo-apenas-para-desenvolvimento)). O token volta no header `Authorization` e deve ser reenviado, igual, em cada requisição:

Linux / macOS / Git Bash:

```bash
TOKEN=$(curl -s -i -X POST http://localhost:8080/login -H "Content-Type: application/json" -d '{"nomeUsuario":"admin","senha":"admin2026"}' | grep -i '^authorization:' | cut -d' ' -f2- | tr -d '\r')
echo "$TOKEN"            # Bearer eyJhbGciOiJIUzUxMiJ9...
curl -H "Authorization: $TOKEN" http://localhost:8080/empresas
```

Windows (PowerShell):

```powershell
$login = Invoke-WebRequest -UseBasicParsing -Method Post -Uri http://localhost:8080/login -ContentType "application/json" -Body '{"nomeUsuario":"admin","senha":"admin2026"}'
$TOKEN = $login.Headers["Authorization"]
curl.exe -H "Authorization: $TOKEN" http://localhost:8080/empresas
```

Windows (CMD): rode `curl -i -X POST http://localhost:8080/login -H "Content-Type: application/json" -d "{\"nomeUsuario\":\"admin\",\"senha\":\"admin2026\"}"`, copie o valor do header `Authorization` e use `curl -H "Authorization: Bearer eyJ..." http://localhost:8080/empresas`.

> No Windows PowerShell 5.1, `curl` é um apelido do `Invoke-WebRequest`, e não o curl de verdade. Por isso é preciso escrever `curl.exe`.
>
> O token expira em **10 minutos** (`jwt.expiration=600000`). Depois disso a API volta a responder `401`: faça login de novo.

A resposta traz os dados de exemplo cadastrados ao iniciar: a empresa **AutoBots São José** (com telefone e endereço), os [usuários de exemplo](#usuários-de-exemplo-apenas-para-desenvolvimento) (a vendedora **Carla Mendes** e o cliente **Dom Pedro**, com CPF, RG, telefone, endereço e e-mail, entre eles, e o fornecedor **Distribuidora Freios Brasil**), o veículo do Dom Pedro (Jeep Compass `BRA2E19`), uma mercadoria desse fornecedor, um serviço e a venda `VND-2026-0001` ligando tudo. Trecho da resposta real (`200 OK`):

```json
{
  "_embedded": {
    "empresas": [
      {
        "id": 1,
        "razaoSocial": "AutoBots Comércio de Autopeças Ltda",
        "nomeFantasia": "AutoBots São José",
        "telefones": [
          {
            "id": 1, "ddd": "12", "numero": "3941-2000",
            "_links": { "self": { "href": "http://localhost:8080/telefones/1" }, "...": "..." }
          }
        ],
        "endereco": { "id": 1, "estado": "São Paulo", "cidade": "São José dos Campos", "...": "..." },
        "cadastro": "29/10/2026 22:42",
        "mercadorias": [ { "id": 1, "nome": "Pastilha de freio dianteira", "quantidade": 40, "valor": 189.9, "...": "..." } ],
        "servicos": [ { "id": 1, "nome": "Troca de pastilhas de freio", "valor": 120.0, "...": "..." } ],
        "_links": {
          "self": { "href": "http://localhost:8080/empresas/1" },
          "empresas": { "href": "http://localhost:8080/empresas" },
          "atualizar": { "href": "http://localhost:8080/empresas/1" },
          "excluir": { "href": "http://localhost:8080/empresas/1" },
          "usuarios": { "href": "http://localhost:8080/empresas/1/usuarios" },
          "novo-usuario": { "href": "http://localhost:8080/empresas/1/usuarios" },
          "mercadorias": { "href": "http://localhost:8080/empresas/1/mercadorias" },
          "servicos": { "href": "http://localhost:8080/empresas/1/servicos" },
          "vendas": { "href": "http://localhost:8080/empresas/1/vendas" }
        }
      }
    ]
  },
  "_links": { "self": { "href": "http://localhost:8080/empresas" } }
}
```

**7) Abra a documentação** em [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html). Pelo Swagger dá para testar todas as rotas no navegador, inclusive com acentos, sem usar o curl: primeiro chame `POST /login` (grupo **autenticacao**), copie o valor do header `authorization` da resposta **sem** a palavra `Bearer`, clique em **Authorize**, cole o token e confirme. A partir daí o Swagger envia o header em todas as chamadas.

> Requer **JDK 17** ou superior (testado no 17 e no 26). O `pom.xml` fixa o Lombok em `1.18.46` e o registra em `annotationProcessorPaths`, necessário a partir do JDK 23, que não executa mais annotation processors do classpath automaticamente.

### Rodando sem MySQL (H2)

Para usar um banco H2 em memória, sem instalar banco e sem alterar o `application.properties`, passe as propriedades na linha de comando (dentro de `automanager`). Os dados somem quando a aplicação para. O `JWT_SECRET` do [passo 4](#passo-a-passo) continua obrigatório.

Windows (PowerShell ou CMD; no CMD, use `mvnw.cmd` sem o `.\`):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:automanager --spring.datasource.driver-class-name=org.h2.Driver --spring.datasource.username=sa --spring.datasource.password="
```

Linux / macOS / Git Bash:

```bash
./mvnw spring-boot:run "-Dspring-boot.run.arguments=--spring.datasource.url=jdbc:h2:mem:automanager --spring.datasource.driver-class-name=org.h2.Driver --spring.datasource.username=sa --spring.datasource.password="
```

Também dá para gerar o jar e rodá-lo direto:

```bash
./mvnw clean package
java -jar target/automanager-0.0.1-SNAPSHOT.jar --spring.datasource.url=jdbc:h2:mem:automanager --spring.datasource.driver-class-name=org.h2.Driver --spring.datasource.username=sa --spring.datasource.password=
```

### Testes automatizados

`.\mvnw.cmd clean package` (Windows) ou `./mvnw clean package` (Linux/macOS) roda os 29 testes do AutoManager com H2 em memória, configurado por `@TestPropertySource`; não é preciso ter MySQL nem definir `JWT_SECRET`, porque os testes trazem um segredo próprio, usado só na suíte. Na ATVIV, a suíte (então com 27 testes) e o passo a passo deste README (login dos quatro perfis, `401` e `403`, senha gravada como hash BCrypt) foram validados contra um MySQL 8.0.46 real, num banco de teste separado e com a conexão informada só por variáveis de ambiente. A classe `ControlesTests` (MockMvc, autenticada com o token do `admin` obtido em `POST /login`) cobre:

- **CRUD de todos os recursos** (empresa, usuário, telefone, endereço, documento, e-mail, credencial usuário/senha, credencial código de barras, mercadoria, serviço, veículo e venda): `POST` (`201` + `Location`), `GET` lista (`200`, `_embedded`), `GET` por id (`200`), `PUT` parcial (`200`), `DELETE` (`204`) e `GET` após `DELETE` (`404` com `ErroRespostaDTO`), sempre conferindo `_links.self`, a coleção, `atualizar`, `excluir` e os links para os relacionados.
- **Fluxo completo**: empresa → usuário criado dentro da empresa → usuário vinculado depois → veículo → mercadoria → serviço → venda, seguindo `_links.cliente` da venda e conferindo `/usuarios/{id}/vendas`, `/veiculos/{id}/vendas`, `/empresas/{id}/vendas` e o desvínculo do usuário.
- **Regras da venda**: cliente sem perfil `CLIENTE`, funcionário sem perfil `VENDEDOR` ou `GERENTE`, veículo de outro dono, venda sem itens (`400`), identificação duplicada (`409`) e participante inexistente (`404`); na mercadoria, fornecedor sem perfil `FORNECEDOR` (`400`) e inexistente (`404`).
- **POST inválido** (`400` com `mensagem`, `status` e `campos`): obrigatórios por grupo, placa fora do padrão (`@Placa`), CPF com dígito verificador errado (`@DocumentoValido`), item sem dono (`@DonoUnico`), data no futuro, e-mail inválido, enum/tipo de credencial inexistente, valores negativos e id não numérico.
- **Exclusão de registro referenciado** (`409`): usuário com vendas/veículos, veículo com vendas, mercadoria e serviço presentes em venda e empresa com usuários; depois de excluir a venda, a exclusão em cadeia passa a responder `204`.
- **Sem recursão e sem senha no JSON**: venda, veículo e usuário não trazem agregados aninhados, e nenhuma listagem contém `senha` nem o valor da senha.
- **OpenAPI**: `/v3/api-docs` responde `200` com `info.title = "AutoManager API"`, a rota `/login` e o esquema `bearerAuth` (`bearerFormat` JWT), e `/swagger-ui/index.html` responde `200`.

A classe `SegurancaTests` cobre a segurança com os usuários de exemplo:

- **Login**: credenciais corretas devolvem `200` com `Authorization: Bearer ...` utilizável; senha errada ou usuário inexistente devolvem `401` em JSON.
- **401**: sem token, token malformado, token expirado e token assinado com outra chave.
- **VENDEDOR**: só cria venda em que ele é o funcionário (`403` com outro funcionário), lista apenas as próprias vendas, não altera nem exclui venda, lê mas não cria mercadoria, só cria/altera usuários `CLIENTE` (nem `FORNECEDOR`) e não se promove; outro vendedor recebe `403` na venda da Carla.
- **CLIENTE**: lê o próprio cadastro e veículos, vê só as próprias vendas, recebe `403` no cadastro de outro usuário, nas próprias credenciais, ao tentar virar administrador, ao criar usuários e em mercadorias.
- **GERENTE**: não lê, altera, exclui nem cria `ADMINISTRADOR` (nem se promove), não vê administradores na listagem, cria vendedores e fornecedores/funcionários, e faz CRUD de `/mercadorias`, `/servicos` e `/vendas` (cria, lista e altera); lê `/empresas` e suas sub-rotas (sem ver administradores em `/empresas/{id}/usuarios`), mas não cria, altera nem exclui empresa nem vínculo de usuário.
- **Token**: a claim `perfis` traz só as roles de acesso do usuário (`ROLE_ADMINISTRADOR`, `ROLE_GERENTE`, `ROLE_VENDEDOR`, `ROLE_CLIENTE`).

Os testes dos microsserviços estão em [Testes dos microsserviços](#testes-dos-microsserviços).

### Solução de problemas

| Sintoma | Causa | O que fazer |
| ------- | ----- | ----------- |
| `Error: JAVA_HOME not found in your environment.` ou `Error: JAVA_HOME is set to an invalid directory.` | `JAVA_HOME` ausente ou apontando para uma pasta errada | Aponte o `JAVA_HOME` para a pasta do JDK 17+ (ex.: `C:\Program Files\Eclipse Adoptium\jdk-17...`) e **abra um terminal novo** |
| `java -version` mostra 8 ou 11, ou o build falha com `release version 17 not supported` | Java antigo no PATH/`JAVA_HOME` | Instale o JDK 17+ e ajuste o `JAVA_HOME` e o PATH para ele |
| `Web server failed to start. Port 8080 was already in use.` | Outro programa usa a porta 8080 | Suba em outra porta: `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"` (ou `./mvnw ...` no Linux/macOS); com o jar, acrescente `--server.port=8081` |
| `Communications link failure` | O MySQL não está rodando ou está em outra porta | Inicie o MySQL (no Windows, serviço `MySQL80` em `services.msc`), confira a porta na URL do `application.properties` ou use o [H2](#rodando-sem-mysql-h2) |
| `Access denied for user 'root'@'localhost'` | Usuário ou senha do MySQL errados | Corrija `spring.datasource.username` e `spring.datasource.password` no `application.properties` |
| A primeira execução demora vários minutos | O wrapper está baixando o Maven e as dependências | É normal e precisa de internet só na primeira vez; as seguintes usam o cache em `~/.m2` |
| Erro ao baixar de `repo.maven.apache.org` (ex.: `Could not transfer artifact`, `Connection timed out`, `Unknown host`) | A rede bloqueia o repositório Maven Central ou exige proxy (comum em redes corporativas ou de faculdade) | Teste em outra rede ou configure o proxy em `~/.m2/settings.xml` e repita o comando |
| `Could not resolve placeholder 'JWT_SECRET' in value "${JWT_SECRET}"` | A variável `JWT_SECRET` não foi definida no terminal em que a aplicação subiu | Faça o [passo 4](#passo-a-passo) no mesmo terminal e suba de novo |
| `A propriedade jwt.secret (variável JWT_SECRET) deve ter ao menos 64 caracteres` | Segredo curto demais para HS512 | Gere outro com `openssl rand -base64 64` (88 caracteres) |
| Toda rota responde `401` | Falta o header `Authorization: Bearer <jwt>`, o token foi copiado pela metade ou expirou (10 minutos) | Faça `POST /login` de novo e reenvie o header completo; no Swagger, use **Authorize** |
| A rota responde `403` | O perfil do usuário logado não tem permissão (veja a [tabela de permissões](#permissões-por-perfil)) | Entre com outro usuário, por exemplo `admin` |
| `permission denied: ./mvnw` (Linux/macOS) | O arquivo perdeu a permissão de execução | `chmod +x mvnw` |
| No Windows, o `curl` com acentos no `-d '...'` responde `400` ("Corpo da requisição inválido ou mal formatado") | O console converte os acentos para outra página de código; no PowerShell 5.1, as aspas internas do JSON também se perdem | Grave o JSON num arquivo e envie com `curl.exe ... -d "@arquivo.json"` (no PowerShell, o `@arquivo` precisa estar entre aspas; no CMD, `-d @arquivo.json`), use o Git Bash ou use o Swagger UI |

## Segurança (JWT e perfis)

### Como funciona a autenticação

1. O cliente envia `POST /login` com `{"nomeUsuario": "...", "senha": "..."}`. O `FiltroAutenticacao` confere a senha contra o hash BCrypt da `CredencialUsuarioSenha` (credencial inativa não entra).
2. Com sucesso, a resposta é `200` com o header `Authorization: Bearer <jwt>`. O JWT é assinado com HS512 usando o `JWT_SECRET` e leva `sub` (nome de usuário), `perfis` (roles de acesso do usuário, ex.: `["ROLE_GERENTE"]`), `iat` e `exp` (10 minutos, `jwt.expiration`). A claim `perfis` serve aos microsserviços; o próprio AutoManager não confia nela. Com falha, `401` com `{"mensagem":"Usuário ou senha inválidos","status":401}`.
3. Em cada requisição, o `FiltroAutorizacao` valida assinatura e validade do token e carrega o usuário pelo `UserDetailsServiceImpl`. Os perfis (`ROLE_ADMINISTRADOR`, `ROLE_GERENTE`, ...) vêm do banco a cada requisição, não do token.
4. Não há sessão no servidor (`STATELESS`), o CSRF está desligado (API sem cookies) e o CORS aceita qualquer origem, expondo os headers `Authorization` e `Location`.

| Situação | Resposta |
| -------- | -------- |
| Sem token, token inválido, expirado ou de usuário removido | `401` `{"mensagem":"Autenticação necessária: informe um token JWT válido no header Authorization","status":401}` |
| Perfil sem permissão para a rota ou para o registro | `403` `{"mensagem":"Acesso negado: o perfil do usuário não permite esta operação","status":403}` |

### Perfis e tipos de usuário

Os tipos de usuário da ATVIII (cliente, fornecedor, funcionário) foram mantidos; as permissões vêm dos perfis da ATVIV (Administrador, Gerente, Vendedor, Cliente).

| Valor de `perfis` | Origem | Dá acesso? | Uso |
| ----------------- | ------ | ---------- | --- |
| `ADMINISTRADOR` | ATVIV | sim | acesso total |
| `GERENTE` | ATVIV | sim | gestão de usuários (exceto administradores), serviços, vendas e mercadorias |
| `VENDEDOR` | ATVIV | sim | atende clientes e registra as próprias vendas; pode ser o funcionário da venda |
| `CLIENTE` | ATVIII e ATVIV | sim | consulta o próprio cadastro e as próprias compras; exigido do cliente da venda |
| `FORNECEDOR` | ATVIII | não | exigido do `fornecedorId` da mercadoria |
| `FUNCIONARIO` | ATVIII | não | identifica quem trabalha na empresa; para ser o funcionário da venda é preciso `VENDEDOR` ou `GERENTE` |

Um usuário pode ter vários valores (ex.: a Carla é `VENDEDOR` e `FUNCIONARIO`). `FORNECEDOR` e `FUNCIONARIO` não geram role no token nem liberam rota: um usuário só com esses tipos não acessa nada. Administrador e gerente podem atribuí-los; o vendedor só cadastra `CLIENTE`.

### Usuários de exemplo (apenas para desenvolvimento)

Criados pelo `Runner` a cada inicialização, com a senha gravada em BCrypt. **Servem só para testes locais**: não use essas senhas em nenhum ambiente real.

| Perfil | Nome | Login (`nomeUsuario`) | Senha |
| ------ | ---- | --------------------- | ----- |
| `ADMINISTRADOR` | Beatriz Nogueira | `admin` | `admin2026` |
| `GERENTE` | Rafael Torres | `gerente` | `gerente2026` |
| `VENDEDOR` + `FUNCIONARIO` | Carla Mendes | `carla.mendes` | `oficina2026` |
| `CLIENTE` | Dom Pedro | `dom.pedro` | `imperador1822` |
| `FORNECEDOR` | Distribuidora Freios Brasil | sem login | — |

A venda de exemplo `VND-2026-0001` tem a Carla como funcionária e o Dom Pedro como cliente. A mercadoria de exemplo tem a Distribuidora Freios Brasil como fornecedora.

### Permissões por perfil

| Perfil | Pode |
| ------ | ---- |
| `ADMINISTRADOR` | CRUD em toda a aplicação, inclusive `/empresas` e usuários `ADMINISTRADOR`; as 10 rotas dos microsserviços |
| `GERENTE` | CRUD de usuários `GERENTE`, `VENDEDOR` e `CLIENTE` (e dos telefones, endereços, documentos, e-mails, credenciais e veículos deles); CRUD de `/servicos`, `/vendas` e `/mercadorias`; `GET` de `/empresas`, `/empresas/{id}`, `/empresas/{id}/usuarios` (sem os administradores), `/empresas/{id}/mercadorias`, `/empresas/{id}/servicos` e `/empresas/{id}/vendas`; as 10 rotas dos microsserviços. Não lê, altera nem remove usuário `ADMINISTRADOR` e não atribui esse perfil |
| `VENDEDOR` | CRUD de usuários que têm apenas o perfil `CLIENTE` (e dos itens deles), sem poder atribuir outro perfil; `GET` de `/servicos` e `/mercadorias`; `POST /vendas` só com ele mesmo como `funcionarioId`; `GET` só das vendas em que ele é o funcionário. Nos microsserviços, `403` |
| `CLIENTE` | `GET` do próprio cadastro (`/usuarios/{id}` e seus telefones, endereço, documentos, e-mails e veículos); `GET` só das vendas em que ele é o cliente. Nos microsserviços, `403` |
| `FORNECEDOR`, `FUNCIONARIO` | nenhuma permissão própria (tipos de cadastro da ATVIII) |

Regras gerais:

- O que a tabela não cita é só do `ADMINISTRADOR` (ex.: `POST`, `PUT` e `DELETE` em `/empresas/**`).
- As listagens devolvem apenas o que o perfil pode ver (ex.: `GET /vendas` do vendedor traz só as vendas dele); acessar um registro de outro dono responde `403`.
- As sub-rotas de usuário (`/usuarios/{id}/veiculos`, `/vendas`, `/credenciais`) e os recursos `/telefones`, `/enderecos`, `/documentos`, `/emails`, `/credenciais` e `/veiculos` seguem a regra do usuário dono. Escrita em empresa e nos seus itens é só do administrador; o gerente só lê.
- Ninguém se promove: o gerente não atribui `ADMINISTRADOR` (nem a si mesmo) e o vendedor não altera o próprio cadastro.
- Os microsserviços da ATVV aceitam só `ADMINISTRADOR` e `GERENTE` e, como repassam o token, o AutoManager continua aplicando as regras acima a cada dado que eles buscam.
- A regra por perfil fica em `@PreAuthorize` (`hasRole`/`hasAnyRole`) nos controles; a regra por registro fica no bean `autorizacao` (`service/AutorizacaoService`), chamado pelo próprio `@PreAuthorize` e pelas listagens.

## Passo a passo de uso da API

Comandos executados com a aplicação recém-iniciada (H2) e respostas reais. Os ids partem de `2` porque o primeiro registro de cada recurso é o dos dados de exemplo. Os `_links` aparecem resumidos com `"...": "..."` onde se repetem.

Todas as chamadas levam o token do **administrador** em `$TOKEN` (veja o [passo 6](#passo-a-passo) de Executando localmente; faça login de novo se passar de 10 minutos). Os usuários `1` a `5` são os [usuários de exemplo](#usuários-de-exemplo-apenas-para-desenvolvimento) (o `5` é o fornecedor), por isso os novos usuários começam no `6`.

Os comandos desta seção usam a sintaxe do **bash** (Linux, macOS, Git Bash ou WSL), com o JSON entre aspas simples. No Windows PowerShell ou CMD, esse formato não funciona: grave o JSON num arquivo e envie com `curl.exe ... -d "@arquivo.json"` (veja [Solução de problemas](#solução-de-problemas)), ou use o Swagger UI.

> **Acentos no `curl` do Windows**: o `curl` converte o texto de `-d '...'` para a página de código do console, e a API responde `400` ("Corpo da requisição inválido ou mal formatado") se o JSON tiver acentos. Por isso os exemplos abaixo não usam acentos. Para enviar acentos, grave o JSON num arquivo UTF-8 e use `-d @arquivo.json`, ou use o Swagger UI.

**1) Cadastrar a empresa**

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/empresas -H "Content-Type: application/json" -d '{"razaoSocial":"Auto Pecas Vale do Paraiba Ltda","nomeFantasia":"AutoBots Taubate","telefones":[{"ddd":"12","numero":"3622-4000"}],"endereco":{"estado":"SP","cidade":"Taubate","bairro":"Centro","rua":"Rua Quatro de Marco","numero":"432","codigoPostal":"12020-270","informacoesAdicionais":"Loja 2"}}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/empresas/2
```

**2) Cadastrar o vendedor já dentro da empresa** e **o cliente** (vinculado por `empresaId`)

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/empresas/2/usuarios -H "Content-Type: application/json" -d '{"nome":"Marcos Oliveira","perfis":["VENDEDOR"],"emails":[{"endereco":"marcos.oliveira@autobots.com.br"}]}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/usuarios/6
```

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/usuarios -H "Content-Type: application/json" -d '{"nome":"Helena Duarte","nomeSocial":"Helena","perfis":["CLIENTE"],"empresaId":2,"documentos":[{"tipo":"CPF","numero":"39053344705","dataEmissao":"2012-08-20"}],"telefones":[{"ddd":"12","numero":"99654-3210"}],"endereco":{"estado":"SP","cidade":"Taubate","bairro":"Independencia","rua":"Avenida Italia","numero":"1500","codigoPostal":"12030-212"},"emails":[{"endereco":"helena.duarte@email.com"}]}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/usuarios/7
```

Um usuário pode ter mais de um perfil (ex.: `"perfis":["GERENTE","VENDEDOR"]`). Um usuário existente também pode ser vinculado depois com `PUT /empresas/2/usuarios/{usuarioId}`.

**3) Criar a credencial do cliente** (o campo `tipo` escolhe a subclasse: `usuarioSenha` ou `codigoBarra`)

```bash
curl -H "Authorization: $TOKEN" -X POST http://localhost:8080/credenciais -H "Content-Type: application/json" -d '{"tipo":"usuarioSenha","nomeUsuario":"helena.duarte","senha":"minhaSenha123","usuarioId":7}'
```

`201 Created`. A senha é aceita na entrada, mas nunca volta no JSON:

```json
{
  "tipo": "usuarioSenha",
  "id": 5,
  "criacao": "29/10/2026 22:42",
  "ultimoAcesso": null,
  "inativo": false,
  "nomeUsuario": "helena.duarte",
  "_links": {
    "self": { "href": "http://localhost:8080/credenciais/5" },
    "credenciais": { "href": "http://localhost:8080/credenciais" },
    "atualizar": { "href": "http://localhost:8080/credenciais/5" },
    "excluir": { "href": "http://localhost:8080/credenciais/5" },
    "usuario": { "href": "http://localhost:8080/usuarios/7" }
  }
}
```

Para inativar: `curl -H "Authorization: $TOKEN" -X PUT http://localhost:8080/credenciais/5 -H "Content-Type: application/json" -d '{"tipo":"usuarioSenha","inativo":true}'` → `200 OK` com `"inativo": true`.

**4) Cadastrar o veículo do cliente**

```bash
curl -H "Authorization: $TOKEN" -X POST http://localhost:8080/veiculos -H "Content-Type: application/json" -d '{"tipo":"HATCH","modelo":"Volkswagen Polo","placa":"FTA3C45","proprietarioId":7}'
```

`201 Created` (`Location: http://localhost:8080/veiculos/2`):

```json
{
  "id": 2,
  "tipo": "HATCH",
  "modelo": "Volkswagen Polo",
  "placa": "FTA3C45",
  "_links": {
    "self": { "href": "http://localhost:8080/veiculos/2" },
    "veiculos": { "href": "http://localhost:8080/veiculos" },
    "atualizar": { "href": "http://localhost:8080/veiculos/2" },
    "excluir": { "href": "http://localhost:8080/veiculos/2" },
    "proprietario": { "href": "http://localhost:8080/usuarios/7" },
    "vendas": { "href": "http://localhost:8080/veiculos/2/vendas" }
  }
}
```

**5) Cadastrar a mercadoria e o serviço da empresa**

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/mercadorias -H "Content-Type: application/json" -d '{"nome":"Filtro de oleo","descricao":"Filtro para motor 1.0 TSI","validade":"2030-06-30","fabricao":"2026-03-01","quantidade":25,"valor":54.9,"empresaId":2}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/mercadorias/2
```

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/servicos -H "Content-Type: application/json" -d '{"nome":"Troca de oleo","descricao":"Oleo 5W30 sintetico e mao de obra","valor":150.0,"empresaId":2}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/servicos/2
```

**6) Registrar a venda** informando tudo por id

```bash
curl -H "Authorization: $TOKEN" -i -X POST http://localhost:8080/vendas -H "Content-Type: application/json" -d '{"identificacao":"VND-2026-0002","empresaId":2,"clienteId":7,"funcionarioId":6,"veiculoId":2,"mercadorias":[2],"servicos":[2]}'
```

```
HTTP/1.1 201
Location: http://localhost:8080/vendas/2
```

**7) Consultar a venda e seguir os `_links`**

```bash
curl -H "Authorization: $TOKEN" http://localhost:8080/vendas/2
```

A resposta completa está em [Exemplo de resposta](#exemplo-de-resposta). A partir dela:

```bash
curl -H "Authorization: $TOKEN" http://localhost:8080/usuarios/7          # _links.cliente
curl -H "Authorization: $TOKEN" http://localhost:8080/usuarios/6          # _links.funcionario
curl -H "Authorization: $TOKEN" http://localhost:8080/veiculos/2          # _links.veiculo
curl -H "Authorization: $TOKEN" http://localhost:8080/usuarios/7/vendas   # _links.vendas do cliente
curl -H "Authorization: $TOKEN" http://localhost:8080/empresas/2/usuarios # usuários da empresa (Marcos e Helena)
```

Todas respondem `200 OK`. `GET /usuarios/7` traz os perfis, os itens embutidos (telefone, endereço, CPF, e-mail e credencial **sem a senha**) e os links `empresa`, `veiculos`, `vendas` e `credenciais`.

**8) Regras em ação** (respostas reais)

```bash
# cliente sem o perfil CLIENTE (usuário 6 é vendedor)
curl -H "Authorization: $TOKEN" -X POST http://localhost:8080/vendas -H "Content-Type: application/json" -d '{"identificacao":"VND-2026-0003","empresaId":2,"clienteId":6,"funcionarioId":6,"mercadorias":[2]}'
# 400 {"mensagem":"O usuário com o id 6 não possui o perfil CLIENTE","status":400}

# veículo de outro dono (veículo 1 é do Dom Pedro)
curl -H "Authorization: $TOKEN" -X POST http://localhost:8080/vendas -H "Content-Type: application/json" -d '{"identificacao":"VND-2026-0003","empresaId":2,"clienteId":7,"funcionarioId":6,"veiculoId":1,"servicos":[2]}'
# 400 {"mensagem":"O veículo com o id 1 não pertence ao cliente com o id 7","status":400}

# identificação repetida
curl -H "Authorization: $TOKEN" -X POST http://localhost:8080/vendas -H "Content-Type: application/json" -d '{"identificacao":"VND-2026-0002","empresaId":2,"clienteId":7,"funcionarioId":6,"servicos":[2]}'
# 409 {"mensagem":"Já existe uma venda com a identificação VND-2026-0002","status":409}

# excluir registro referenciado
curl -H "Authorization: $TOKEN" -X DELETE http://localhost:8080/usuarios/7
# 409 {"mensagem":"O usuário com o id 7 possui 1 venda(s) registrada(s) e não pode ser excluído","status":409}
curl -H "Authorization: $TOKEN" -X DELETE http://localhost:8080/mercadorias/2
# 409 {"mensagem":"A mercadoria com o id 2 faz parte de uma venda e não pode ser excluída","status":409}

# depois de excluir a venda, a mercadoria pode ser excluída
curl -H "Authorization: $TOKEN" -X DELETE http://localhost:8080/vendas/2        # 204
curl -H "Authorization: $TOKEN" -X DELETE http://localhost:8080/mercadorias/2   # 204
```

**9) Segurança em ação** (respostas reais)

```bash
# sem token
curl -X GET http://localhost:8080/vendas
# 401 {"mensagem":"Autenticação necessária: informe um token JWT válido no header Authorization","status":401}

# vendedora Carla tentando registrar venda em nome de outro funcionário (usuário 2 é o gerente)
CARLA=$(curl -s -i -X POST http://localhost:8080/login -H "Content-Type: application/json" -d '{"nomeUsuario":"carla.mendes","senha":"oficina2026"}' | grep -i '^authorization:' | cut -d' ' -f2- | tr -d '\r')
curl -H "Authorization: $CARLA" -X POST http://localhost:8080/vendas -H "Content-Type: application/json" -d '{"identificacao":"VND-2026-0004","empresaId":1,"clienteId":4,"funcionarioId":2,"servicos":[1]}'
# 403 {"mensagem":"Acesso negado: o perfil do usuário não permite esta operação","status":403}

# cliente Dom Pedro lendo o cadastro de outro usuário
DOM=$(curl -s -i -X POST http://localhost:8080/login -H "Content-Type: application/json" -d '{"nomeUsuario":"dom.pedro","senha":"imperador1822"}' | grep -i '^authorization:' | cut -d' ' -f2- | tr -d '\r')
curl -H "Authorization: $DOM" http://localhost:8080/usuarios/3
# 403 {"mensagem":"Acesso negado: o perfil do usuário não permite esta operação","status":403}
```

## Níveis de maturidade (RMM)

| Nível | Requisito                         | Como foi aplicado |
| ----- | --------------------------------- | ----------------- |
| 0     | Uso do protocolo HTTP             | API REST sobre HTTP com corpo JSON (HAL) |
| 1     | URI única por recurso             | `/empresas`, `/usuarios`, `/mercadorias`, `/servicos`, `/veiculos`, `/vendas`, `/telefones`, `/enderecos`, `/documentos`, `/emails`, `/credenciais`; cada registro em `/{recurso}/{id}` |
| 2     | Uso dos métodos e suas semânticas | `POST`, `GET`, `PUT`, `DELETE` com `ResponseEntity`: `201 Created` + header `Location`, `200 OK`, `204 No Content`, `400`, `401`, `403`, `404`, `409` |
| 3     | HATEOAS                           | Entidades estendem `RepresentationModel`; um `AdicionadorLink*` por entidade (pacote `modelo`) monta os links com `WebMvcLinkBuilder`; listagens devolvem `CollectionModel` |

## Rotas

Todos os recursos têm o mesmo CRUD:

| Verbo    | Caminho            | Descrição                         | Status |
| -------- | ------------------ | --------------------------------- | ------ |
| `POST`   | `/{recurso}`       | cadastra (dono/relacionados por id no corpo) | `201` + `Location` |
| `GET`    | `/{recurso}`       | lista (`CollectionModel`)         | `200` |
| `GET`    | `/{recurso}/{id}`  | busca por id                      | `200` |
| `PUT`    | `/{recurso}/{id}`  | atualização parcial (campo ausente mantém o valor) | `200` |
| `DELETE` | `/{recurso}/{id}`  | remove                            | `204` |

Particularidades de cada recurso:

| Recurso | Dono / relacionados no `POST` | Rotas extras | `DELETE` responde `409` quando |
| ------- | ----------------------------- | ------------ | ------------------------------ |
| `/empresas` | (aceita `telefones` e `endereco` embutidos) | `POST` `/empresas/{id}/usuarios` (cria usuário na empresa, `201`) · `GET` `/empresas/{id}/usuarios` · `PUT` `/empresas/{id}/usuarios/{usuarioId}` (vincula existente, `200`) · `DELETE` `/empresas/{id}/usuarios/{usuarioId}` (desvincula, `204`) · `GET` `/empresas/{id}/mercadorias`, `/servicos`, `/vendas` | tem usuários ou vendas |
| `/usuarios` | `perfis` (`ADMINISTRADOR`, `GERENTE`, `VENDEDOR`, `CLIENTE`), `empresaId` opcional; aceita `telefones`, `endereco`, `documentos`, `emails` e `credenciais` embutidos | `GET` `/usuarios/{id}/veiculos`, `/vendas`, `/credenciais` | tem vendas, veículos ou mercadorias fornecidas |
| `/veiculos` | `proprietarioId` | `GET` `/veiculos/{id}/vendas` | tem vendas |
| `/mercadorias` | `empresaId`, `fornecedorId` opcional (usuário com perfil `FORNECEDOR`) | — | está em alguma venda |
| `/servicos` | `empresaId` | — | está em alguma venda |
| `/vendas` | `empresaId`, `clienteId`, `funcionarioId`, `veiculoId` (opcional), `mercadorias` e `servicos` (listas de ids) | — | — |
| `/telefones` | `usuarioId` **ou** `empresaId` | — | — |
| `/enderecos` | `usuarioId` **ou** `empresaId` (`409` se o dono já tem endereço) | — | — |
| `/documentos` | `usuarioId` | — | — |
| `/emails` | `usuarioId` | — | — |
| `/credenciais` | `usuarioId` e `tipo` (`usuarioSenha` ou `codigoBarra`); inativar = `PUT` com `"inativo": true` | — | — |

Além do CRUD, `POST /login` (público) autentica e devolve o JWT. Todas as outras rotas exigem `Authorization: Bearer <jwt>` e respeitam as [permissões por perfil](#permissões-por-perfil) (`401` sem token válido, `403` sem permissão).

Toda rota com `{id}` inexistente responde `404`. Listagens vazias respondem `200` sem a chave `_embedded`. O `PUT /usuarios/{id}` altera nome, nome social, perfis e o endereço já existente; telefones, documentos, e-mails e credenciais têm rotas próprias.

## Links HATEOAS

As respostas usam o formato HAL (`application/hal+json`; com `Accept: application/json` o corpo é o mesmo). Os links ficam em `_links` de cada recurso, inclusive nos itens embutidos.

| Recurso                     | Rel                                   | Aponta para |
| --------------------------- | ------------------------------------- | ----------- |
| todos                       | `self` / `atualizar` / `excluir`      | `/{recurso}/{id}` (`GET` / `PUT` / `DELETE`) |
| todos                       | `empresas`, `usuarios`, `vendas`, ... | coleção do próprio recurso |
| empresa                     | `usuarios`, `novo-usuario`, `mercadorias`, `servicos`, `vendas` | `/empresas/{id}/...` |
| usuário                     | `empresa`                             | `/empresas/{empresaId}` (quando vinculado) |
| usuário                     | `veiculos`, `vendas`, `credenciais`   | `/usuarios/{id}/...` |
| venda                       | `cliente`, `funcionario`              | `/usuarios/{id}` |
| venda                       | `veiculo`, `empresa`                  | `/veiculos/{id}`, `/empresas/{id}` |
| veículo                     | `proprietario`, `vendas`              | `/usuarios/{id}`, `/veiculos/{id}/vendas` |
| mercadoria                  | `empresa`, `fornecedor`               | `/empresas/{id}`, `/usuarios/{id}` |
| serviço                     | `empresa`                             | `/empresas/{id}` |
| credencial                  | `usuario`                             | `/usuarios/{id}` |
| sub-coleções (`/empresas/{id}/usuarios`, ...) | `self` e o dono (`empresa`, `usuario`, `veiculo`) | a própria sub-coleção e o recurso pai |

**Sem ciclos no JSON**: os itens sem associações de saída (telefone, endereço, documento, e-mail, credencial, mercadoria e serviço) aparecem embutidos. As referências entre agregados (usuário, empresa, veículo e venda) nunca são serializadas (`@JsonIgnore`) e aparecem só como links. Por isso a serialização não entra em recursão.

## Exemplo de requisição

`POST /usuarios` (cliente com todos os itens embutidos):

```json
{
  "nome": "Helena Duarte",
  "nomeSocial": "Helena",
  "perfis": ["CLIENTE"],
  "empresaId": 2,
  "documentos": [ { "tipo": "CPF", "numero": "39053344705", "dataEmissao": "2012-08-20" } ],
  "telefones": [ { "ddd": "12", "numero": "99654-3210" } ],
  "endereco": {
    "estado": "SP",
    "cidade": "Taubate",
    "bairro": "Independencia",
    "rua": "Avenida Italia",
    "numero": "1500",
    "codigoPostal": "12030-212"
  },
  "emails": [ { "endereco": "helena.duarte@email.com" } ],
  "credenciais": [ { "tipo": "codigoBarra", "codigo": "7891234567895" } ]
}
```

`POST /vendas`:

```json
{
  "identificacao": "VND-2026-0002",
  "empresaId": 2,
  "clienteId": 7,
  "funcionarioId": 6,
  "veiculoId": 2,
  "mercadorias": [2],
  "servicos": [2]
}
```

## Exemplo de resposta

Capturada da aplicação rodando: `GET /vendas/2` → `200 OK` (venda do passo a passo).

```json
{
  "id": 2,
  "cadastro": "29/10/2026 22:42",
  "identificacao": "VND-2026-0002",
  "mercadorias": [
    {
      "id": 2,
      "validade": "2030-06-30",
      "fabricao": "2026-03-01",
      "cadastro": "29/10/2026 22:42",
      "nome": "Filtro de oleo",
      "quantidade": 25,
      "valor": 54.9,
      "descricao": "Filtro para motor 1.0 TSI",
      "_links": {
        "self": { "href": "http://localhost:8080/mercadorias/2" },
        "mercadorias": { "href": "http://localhost:8080/mercadorias" },
        "atualizar": { "href": "http://localhost:8080/mercadorias/2" },
        "excluir": { "href": "http://localhost:8080/mercadorias/2" },
        "empresa": { "href": "http://localhost:8080/empresas/2" }
      }
    }
  ],
  "servicos": [
    {
      "id": 2,
      "nome": "Troca de oleo",
      "valor": 150.0,
      "descricao": "Oleo 5W30 sintetico e mao de obra",
      "_links": {
        "self": { "href": "http://localhost:8080/servicos/2" },
        "servicos": { "href": "http://localhost:8080/servicos" },
        "atualizar": { "href": "http://localhost:8080/servicos/2" },
        "excluir": { "href": "http://localhost:8080/servicos/2" },
        "empresa": { "href": "http://localhost:8080/empresas/2" }
      }
    }
  ],
  "_links": {
    "self": { "href": "http://localhost:8080/vendas/2" },
    "vendas": { "href": "http://localhost:8080/vendas" },
    "atualizar": { "href": "http://localhost:8080/vendas/2" },
    "excluir": { "href": "http://localhost:8080/vendas/2" },
    "cliente": { "href": "http://localhost:8080/usuarios/7" },
    "funcionario": { "href": "http://localhost:8080/usuarios/6" },
    "veiculo": { "href": "http://localhost:8080/veiculos/2" },
    "empresa": { "href": "http://localhost:8080/empresas/2" }
  }
}
```

Trecho de `GET /usuarios/7` → `200 OK`, mostrando a credencial polimórfica (já inativada) sem a senha:

```json
{
  "id": 7,
  "nome": "Helena Duarte",
  "nomeSocial": "Helena",
  "perfis": ["CLIENTE"],
  "documentos": [
    { "id": 4, "tipo": "CPF", "dataEmissao": "2012-08-20", "numero": "39053344705", "_links": { "...": "..." } }
  ],
  "credenciais": [
    {
      "tipo": "usuarioSenha",
      "id": 5,
      "criacao": "29/10/2026 22:42",
      "ultimoAcesso": null,
      "inativo": true,
      "nomeUsuario": "helena.duarte",
      "_links": { "...": "...", "usuario": { "href": "http://localhost:8080/usuarios/7" } }
    }
  ],
  "mercadorias": [],
  "_links": {
    "self": { "href": "http://localhost:8080/usuarios/7" },
    "usuarios": { "href": "http://localhost:8080/usuarios" },
    "atualizar": { "href": "http://localhost:8080/usuarios/7" },
    "excluir": { "href": "http://localhost:8080/usuarios/7" },
    "empresa": { "href": "http://localhost:8080/empresas/2" },
    "veiculos": { "href": "http://localhost:8080/usuarios/7/veiculos" },
    "vendas": { "href": "http://localhost:8080/usuarios/7/vendas" },
    "credenciais": { "href": "http://localhost:8080/usuarios/7/credenciais" }
  }
}
```

## Validações e erros

A validação acontece em duas etapas:

1. **No controle** (`@RequestBody @Valid`, grupo `Default`): formato dos campos informados, como `@Size`, `@Pattern` (DDD, telefone, CEP, código de barras), `@Email`, `@Positive`/`@PositiveOrZero`, `@PastOrPresent` (emissão, fabricação), `@Future` (validade) e as anotações customizadas `@Placa` e `@DocumentoValido`.
2. **No service** (`@Validated` com grupos): `@Validated(Criacao.class)` exige os campos obrigatórios só no `POST`, `@Validated(Atualizacao.class)` deixa o `PUT` parcial (ex.: `perfis` pode ser omitido, mas não enviado vazio) e o grupo `Vinculo` exige o dono (`usuarioId`/`empresaId`, `@DonoUnico`) só quando o item é cadastrado pela rota própria, e não quando vem embutido no usuário ou na empresa.

| Anotação customizada | Onde | Regra |
| -------------------- | ---- | ----- |
| `@Placa`             | `VeiculoDTO.placa` | padrão antigo `ABC-1234`/`ABC1234` ou Mercosul `ABC1D23` |
| `@DocumentoValido`   | `DocumentoDTO` (classe) | CPF e CNPJ com dígitos verificadores, CNH com 11 dígitos, RG de 5 a 14 caracteres, passaporte com 2 letras + 6 dígitos |
| `@DonoUnico`         | `TelefoneDTO`, `EnderecoDTO` (classe, grupo `Vinculo`) | exatamente um entre `usuarioId` e `empresaId` |

Falhas de validação retornam o `ErroRespostaDTO` com o mapa `campos` (campo → mensagem):

```json
{
  "mensagem": "Dados inválidos",
  "status": 400,
  "campos": {
    "nome": "O nome do usuário deve ser informado",
    "perfis": "Informe ao menos um perfil: ADMINISTRADOR, GERENTE, VENDEDOR, CLIENTE, FORNECEDOR ou FUNCIONARIO"
  }
}
```

```json
{ "mensagem": "Dados inválidos", "status": 400, "campos": { "placa": "A placa deve seguir o padrão ABC-1234 ou Mercosul ABC1D23" } }
{ "mensagem": "Dados inválidos", "status": 400, "campos": { "numero": "Número inválido para o tipo CPF" } }
{ "mensagem": "Dados inválidos", "status": 400, "campos": { "usuarioId": "Informe exatamente um dono: usuarioId ou empresaId" } }
```

Os demais erros vêm de exceções customizadas (`RecursoNaoEncontradoException`, `RegraNegocioException`, `ConflitoException`), tratadas no `GlobalExceptionHandler` (`@RestControllerAdvice`) sem `try/catch` nos controles:

```json
{ "mensagem": "Nenhum usuário encontrado com o id 99", "status": 404 }
```

| Situação | Status HTTP |
| -------- | ----------- |
| Campo obrigatório ausente, formato inválido, JSON malformado, enum ou `tipo` de credencial inexistente, id não numérico | `400` |
| Regra de negócio: perfil incompatível na venda, veículo de outro dono, venda sem itens, item de outra empresa, funcionário da venda sem perfil `VENDEDOR` ou `GERENTE`, fornecedor sem perfil `FORNECEDOR`, validade anterior à fabricação, tipo de credencial trocado no `PUT` | `400` |
| Login com usuário/senha inválidos; rota protegida sem token, com token inválido ou expirado | `401` |
| Perfil sem permissão para a rota ou para o registro (`@PreAuthorize`, `AccessDeniedException`) | `403` |
| Registro não encontrado | `404` |
| Dado duplicado (identificação da venda, placa, número de documento, nome de usuário/código da credencial), endereço repetido, usuário já vinculado a outra empresa, exclusão de registro referenciado | `409` |
| Erro inesperado | `500` |

## Documentação (Swagger)

Com a aplicação rodando:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Especificação OpenAPI (JSON): [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

A classe `configuracao/OpenApiConfig` (`@Configuration` + `@Bean OpenAPI`) define título **AutoManager API**, descrição e versão `1.0.0`. Cada controle tem `@Tag` e cada rota tem `@Operation(summary = ...)`. A mesma classe registra o esquema de segurança `bearerAuth` (HTTP `bearer`, `bearerFormat` JWT) como requisito global e documenta o `POST /login`, que fica público. Para testar pelo navegador: execute `POST /login`, copie o token do header `authorization` (sem `Bearer `), clique em **Authorize**, cole e confirme; as chamadas seguintes saem com o header. `/swagger-ui/**`, `/swagger-ui.html` e `/v3/api-docs/**` não exigem token.

## Microsserviços (ATVV)

Atividade ATVV ("microsserviços"): cinco APIs REST, cada uma um microsserviço Spring Boot independente, que montam relatórios consultando o AutoManager com **RestTemplate**, no modelo do exemplo do professor ([atvv-autobots-microsservico-spring](https://github.com/gerson-pn/atvv-autobots-microsservico-spring)). Os microsserviços não têm banco: cada requisição é atendida com dados buscados na hora no AutoManager, repassando o mesmo token JWT recebido.

### Arquitetura

```mermaid
flowchart LR
    U[Cliente HTTP / Swagger] -- "POST /login" --> AM
    U -- "Bearer JWT" --> C[clientes :8081]
    U -- "Bearer JWT" --> F[funcionarios :8082]
    U -- "Bearer JWT" --> CA[catalogo :8083]
    U -- "Bearer JWT" --> V[vendas :8084]
    U -- "Bearer JWT" --> VE[veiculos :8085]
    C & F & CA & V & VE -- "RestTemplate + mesmo Authorization" --> AM[AutoManager :8080]
    AM --> DB[(MySQL av3DW3 ou H2)]
```

- O usuário faz login no AutoManager e usa o mesmo token em qualquer microsserviço.
- Cada microsserviço valida o token sozinho (HS512, com o mesmo `JWT_SECRET` do AutoManager) e lê os perfis da claim `perfis`. Só `ADMINISTRADOR` e `GERENTE` passam; `VENDEDOR` e `CLIENTE` recebem `403`.
- Para buscar os dados, o microsserviço chama o AutoManager com o `Authorization` recebido (o token não é guardado). O AutoManager aplica de novo as regras dele; por isso o gerente não vê administradores.
- O módulo `comum` reúne o filtro JWT, a configuração do Spring Security, o cliente RestTemplate (`automanager.url`), o tratamento de erros e a configuração do OpenAPI. Os cinco apps só têm controle, service e DTOs.
- Nenhuma resposta traz credenciais nem senhas: os microsserviços montam DTOs próprios com os campos de cada relatório.

### APIs

Todas as rotas são `GET` e exigem `Authorization: Bearer <jwt>` de um `ADMINISTRADOR` ou `GERENTE`. As listas sem `/empresa/{empresaId}` devolvem um item por empresa, com `empresa: {id, razaoSocial, nomeFantasia}`.

| Microsserviço | Porta | Rotas | O que devolve |
| ------------- | ----- | ----- | ------------- |
| `clientes` | 8081 | `/clientes`, `/clientes/empresa/{empresaId}` | Usuários com perfil `CLIENTE`: id, nome, nome social, documentos, telefones, endereço, e-mails e veículos |
| `funcionarios` | 8082 | `/funcionarios`, `/funcionarios/empresa/{empresaId}` | Usuários com `FUNCIONARIO`, `VENDEDOR` ou `GERENTE` (nunca `ADMINISTRADOR`), com os perfis, documentos, telefones, endereço e e-mails |
| `catalogo` | 8083 | `/catalogo`, `/catalogo/empresa/{empresaId}` | Mercadorias (id, nome, descrição, valor, quantidade, `fabricacao`, validade, cadastro, `fornecedorId`) e serviços (id, nome, descrição, valor, cadastro) |
| `vendas` | 8084 | `/itens-vendidos?inicio=yyyy-MM-dd&fim=yyyy-MM-dd`, `/itens-vendidos/empresa/{empresaId}?inicio=...&fim=...` | Itens vendidos no período: `tipo` (`MERCADORIA`/`SERVICO`), id, nome, valor, `vendaId`, identificação e `dataVenda`, em ordem cronológica |
| `veiculos` | 8085 | `/veiculos-atendidos`, `/veiculos-atendidos/empresa/{empresaId}` | Veículos distintos com ao menos uma venda na empresa: id, tipo, modelo, placa, `proprietario: {id, nome}` e ids das vendas |

Datas:

- As datas saem no formato do AutoManager: `dd/MM/yyyy HH:mm` para cadastro e data da venda, e `yyyy-MM-dd` para `dataEmissao`, `fabricacao` e `validade`.
- Em `/itens-vendidos`, `inicio` e `fim` são obrigatórios e inclusivos: valem de `inicio` às 00:00 até `fim` às 23:59, comparados com o `cadastro` da venda (`dd/MM/yyyy HH:mm`, fuso America/Sao_Paulo). A resposta repete o período usado em `inicio` e `fim`, no mesmo formato.
- Em `/veiculos-atendidos`, se o AutoManager negar (`403`) ou não achar (`404`) o proprietário de um veículo, o veículo sai com `"proprietario": null` em vez de a resposta inteira falhar.

### Como executar

Ordem: **primeiro o AutoManager**, depois os microsserviços (em qualquer ordem). Todos precisam do **mesmo** `JWT_SECRET`, porque os microsserviços validam a assinatura do token emitido pelo AutoManager. `AUTOMANAGER_URL` é opcional (padrão `http://localhost:8080`).

1. Gere o segredo uma vez (veja o [passo 4](#passo-a-passo)) e use o mesmo valor em todos os terminais.
2. Suba o AutoManager como em [Passo a passo](#passo-a-passo).
3. Compile os microsserviços uma vez e suba cada um num terminal, com o mesmo `JWT_SECRET`:

Linux / macOS / Git Bash:

```bash
cd microsservicos
./mvnw clean package -DskipTests
export JWT_SECRET="mesmo-valor-do-automanager"
export AUTOMANAGER_URL=http://localhost:8080
java -jar clientes/target/clientes-0.0.1-SNAPSHOT.jar
java -jar funcionarios/target/funcionarios-0.0.1-SNAPSHOT.jar
java -jar catalogo/target/catalogo-0.0.1-SNAPSHOT.jar
java -jar vendas/target/vendas-0.0.1-SNAPSHOT.jar
java -jar veiculos/target/veiculos-0.0.1-SNAPSHOT.jar
```

Windows (PowerShell):

```powershell
cd microsservicos
.\mvnw.cmd clean package -DskipTests
$env:JWT_SECRET = "mesmo-valor-do-automanager"
$env:AUTOMANAGER_URL = "http://localhost:8080"
java -jar clientes\target\clientes-0.0.1-SNAPSHOT.jar
java -jar funcionarios\target\funcionarios-0.0.1-SNAPSHOT.jar
java -jar catalogo\target\catalogo-0.0.1-SNAPSHOT.jar
java -jar vendas\target\vendas-0.0.1-SNAPSHOT.jar
java -jar veiculos\target\veiculos-0.0.1-SNAPSHOT.jar
```

Cada `java -jar` ocupa o terminal: abra um terminal para cada microsserviço e defina as variáveis em cada um (no CMD, `set JWT_SECRET=...` e `set AUTOMANAGER_URL=...`). Para parar, use `Ctrl+C` em cada terminal.

### Login e chamadas com curl

```bash
TOKEN=$(curl -s -i -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"nomeUsuario":"gerente","senha":"gerente2026"}' | tr -d '\r' | grep -i '^authorization:' | cut -d' ' -f2-)

curl -H "Authorization: $TOKEN" http://localhost:8081/clientes
curl -H "Authorization: $TOKEN" http://localhost:8082/funcionarios/empresa/1
curl -H "Authorization: $TOKEN" http://localhost:8083/catalogo/empresa/1
curl -H "Authorization: $TOKEN" "http://localhost:8084/itens-vendidos?inicio=2026-01-01&fim=2026-12-31"
curl -H "Authorization: $TOKEN" http://localhost:8085/veiculos-atendidos/empresa/1
```

No PowerShell, use `curl.exe` e pegue o token assim: `$TOKEN = (Invoke-WebRequest -Method Post -Uri http://localhost:8080/login -ContentType "application/json" -Body '{"nomeUsuario":"gerente","senha":"gerente2026"}').Headers.Authorization`. O token vale 10 minutos.

### Swagger dos microsserviços

Cada microsserviço tem o próprio Swagger UI, público, com o botão **Authorize** (esquema `bearerAuth`): cole o token sem o prefixo `Bearer `.

| Microsserviço | Swagger UI | OpenAPI |
| ------------- | ---------- | ------- |
| clientes | http://localhost:8081/swagger-ui/index.html | http://localhost:8081/v3/api-docs |
| funcionarios | http://localhost:8082/swagger-ui/index.html | http://localhost:8082/v3/api-docs |
| catalogo | http://localhost:8083/swagger-ui/index.html | http://localhost:8083/v3/api-docs |
| vendas | http://localhost:8084/swagger-ui/index.html | http://localhost:8084/v3/api-docs |
| veiculos | http://localhost:8085/swagger-ui/index.html | http://localhost:8085/v3/api-docs |

### Erros

Todos os erros saem no formato do AutoManager, `{"mensagem": ..., "status": ..., "campos": {...}}` (`campos` só quando há campo inválido).

| Status | Quando |
| ------ | ------ |
| `401` | Sem token, token malformado, expirado, assinado com outro segredo ou com algoritmo diferente de HS512; também quando o AutoManager recusa o token |
| `403` | Perfil `VENDEDOR` ou `CLIENTE` (ou qualquer perfil sem `ADMINISTRADOR`/`GERENTE`) |
| `404` | Empresa inexistente em `/.../empresa/{empresaId}` (mensagem repassada do AutoManager) |
| `400` | `empresaId` não numérico; em `/itens-vendidos`, `inicio`/`fim` ausentes, fora do formato `yyyy-MM-dd` ou `inicio` depois de `fim` (o período é conferido antes de consultar o AutoManager) |
| `503` | AutoManager fora do ar, ou respondendo com outro erro ou com data fora do formato esperado |

### Testes dos microsserviços

`./mvnw clean package` (ou `.\mvnw.cmd clean package`) dentro de `microsservicos` roda 41 testes (clientes 9, funcionarios 7, catalogo 7, vendas 10, veiculos 8) com MockMvc e `MockRestServiceServer` no lugar do AutoManager, e tokens assinados com um segredo só de teste. Em cada API:

- `401` sem token e com token malformado, expirado, de outro segredo e HS256; `403` para `VENDEDOR` e `CLIENTE`; `/v3/api-docs` público com `bearerAuth`.
- `200` para `ADMINISTRADOR` e `GERENTE` com o conteúdo montado conferido campo a campo, e o `Authorization` repassado ao AutoManager.
- `404` repassado para empresa inexistente; nenhuma resposta contém `senha`, `credenciais`, `nomeUsuario` nem os valores das senhas.
- vendas: limites inclusivos (00:00 do início e 23:59 do fim) e `400` para data inválida, `inicio` depois de `fim` e parâmetro ausente, sem chamar o AutoManager.
- veiculos: proprietário negado (`403`) ou inexistente (`404`) sai como `null`; falha do AutoManager ao buscar o veículo dá `503`. clientes: `400` para `empresaId` não numérico e `503` com o AutoManager fora do ar.

### Validação ponta a ponta

Em 04/12/2026, com o MySQL desligado, o AutoManager foi executado com H2 em memória (conexão informada por variáveis `SPRING_DATASOURCE_*`, sem alterar o `application.properties`) e os cinco microsserviços pelos jars, todos com um `JWT_SECRET` gerado por `openssl rand -base64 64`. Com os tokens de `admin` e `gerente`, as 10 rotas responderam `200` com os dados do seed e sem credenciais; sem token, `401`; com `carla.mendes` e `dom.pedro`, `403`. Também foram conferidos `404` (empresa 999), `400` (`inicio` depois de `fim`), `401` (token inválido), Swagger `200` e `503` com o AutoManager parado. A execução com MySQL não foi refeita para a ATVV.

### Solução de problemas (microsserviços)

| Sintoma | Causa | O que fazer |
| ------- | ----- | ----------- |
| Toda rota do microsserviço responde `401`, mas o token funciona no AutoManager | `JWT_SECRET` diferente entre AutoManager e microsserviço | Defina exatamente o mesmo valor nos dois terminais e suba de novo |
| `A propriedade jwt.secret (variável JWT_SECRET) deve ter ao menos 64 caracteres...` ou `Could not resolve placeholder 'JWT_SECRET'` | Variável ausente ou curta no terminal do microsserviço | Defina `JWT_SECRET` no mesmo terminal antes do `java -jar` |
| `503` "AutoManager indisponível" | AutoManager parado, em outra porta ou em outra máquina | Suba o AutoManager primeiro ou ajuste `AUTOMANAGER_URL` |
| `403` com usuário que funciona no AutoManager | Os microsserviços só aceitam `ADMINISTRADOR` e `GERENTE` | Entre com `admin` ou `gerente` |
| `Port 808x was already in use` | Outro processo na porta | Feche o processo ou suba com `--server.port=<outra>` no fim do `java -jar` |
| `/itens-vendidos` responde `400` | `inicio`/`fim` ausentes, fora de `yyyy-MM-dd` ou invertidos | Envie, por exemplo, `?inicio=2026-01-01&fim=2026-12-31` |

## Diagrama das entidades

```mermaid
classDiagram
    class Empresa {
        Long id
        String razaoSocial
        String nomeFantasia
        Date cadastro
    }
    class Usuario {
        Long id
        String nome
        String nomeSocial
        Set~PerfilUsuario~ perfis
    }
    class Telefone {
        Long id
        String ddd
        String numero
    }
    class Endereco {
        Long id
        String estado
        String cidade
        String bairro
        String rua
        String numero
        String codigoPostal
        String informacoesAdicionais
    }
    class Email {
        Long id
        String endereco
    }
    class Documento {
        Long id
        TipoDocumento tipo
        Date dataEmissao
        String numero
    }
    class Credencial {
        <<abstract>>
        Long id
        Date criacao
        Date ultimoAcesso
        boolean inativo
    }
    class CredencialUsuarioSenha {
        String nomeUsuario
        String senha
    }
    class CredencialCodigoBarra {
        String codigo
    }
    class Mercadoria {
        Long id
        Date validade
        Date fabricao
        Date cadastro
        String nome
        long quantidade
        double valor
        String descricao
    }
    class Servico {
        Long id
        String nome
        double valor
        String descricao
    }
    class Veiculo {
        Long id
        TipoVeiculo tipo
        String modelo
        String placa
    }
    class Venda {
        Long id
        Date cadastro
        String identificacao
    }
    class PerfilUsuario {
        <<enumeration>>
        ADMINISTRADOR
        GERENTE
        VENDEDOR
        CLIENTE
        FORNECEDOR
        FUNCIONARIO
    }
    class TipoDocumento {
        <<enumeration>>
        CPF
        CNPJ
        RG
        CNH
        PASSAPORTE
    }
    class TipoVeiculo {
        <<enumeration>>
        HATCH
        SEDA
        SUV
        PICKUP
        SW
    }

    Empresa "1" --> "*" Telefone : telefones
    Empresa "1" --> "0..1" Endereco : endereco
    Empresa "1" --> "*" Usuario : usuarios
    Empresa "1" --> "*" Mercadoria : mercadorias
    Empresa "1" --> "*" Servico : servicos
    Empresa "1" --> "*" Venda : vendas
    Usuario "1" --> "*" Telefone : telefones
    Usuario "1" --> "0..1" Endereco : endereco
    Usuario "1" --> "*" Documento : documentos
    Usuario "1" --> "*" Email : emails
    Usuario "1" --> "*" Credencial : credenciais
    Usuario "1" --> "*" Mercadoria : mercadorias
    Usuario "*" --> "*" Venda : vendas
    Usuario "1" <-- "*" Veiculo : proprietario
    Veiculo "0..1" <-- "*" Venda : veiculo
    Venda "*" --> "1" Usuario : cliente
    Venda "*" --> "1" Usuario : funcionario
    Venda "*" --> "*" Mercadoria : mercadorias
    Venda "*" --> "*" Servico : servicos
    Credencial <|-- CredencialUsuarioSenha
    Credencial <|-- CredencialCodigoBarra
    Usuario ..> PerfilUsuario
    Documento ..> TipoDocumento
    Veiculo ..> TipoVeiculo
```

## Notas

- `cadastro` (empresa, mercadoria, serviço e venda) e `criacao` (credencial) são preenchidos automaticamente no service e exibidos como `dd/MM/yyyy HH:mm` (fuso America/Sao_Paulo). As datas só de dia (`dataEmissao`, `validade`, `fabricao`) usam `yyyy-MM-dd`.
- Os enums são gravados como texto (`@Enumerated(EnumType.STRING)`), e a credencial usa herança `JOINED` com o campo `tipo` (`usuarioSenha`/`codigoBarra`) no JSON de entrada e de saída.
- A senha da credencial é *write-only*: entra no `POST`/`PUT`, mas nunca sai no JSON, e é gravada com hash BCrypt (na criação e em toda troca de senha).
- Uma venda entra em `vendas` tanto do cliente quanto do funcionário, por isso `/usuarios/{id}/vendas` lista as compras de um cliente e os atendimentos de um vendedor ou gerente.
- As associações são `LAZY`, e as listagens carregam as coleções em lote (`hibernate.default_batch_fetch_size=50`, `batch_fetch_style=dynamic`), sem N+1: `GET /usuarios` executou 8 consultas SQL tanto com 2 quanto com 22 usuários cadastrados.
- As entidades usam igualdade por identidade (classe `Entidade`), porque o `equals` do `RepresentationModel` compara links e faria itens novos se fundirem nos `Set`.

---

## Autor

Desenvolvido por **Rodolfo Ferreira** — [github.com/Clown0o0](https://github.com/Clown0o0)
