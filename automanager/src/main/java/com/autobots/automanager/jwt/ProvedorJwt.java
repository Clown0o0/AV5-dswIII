package com.autobots.automanager.jwt;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;

@Component
public class ProvedorJwt {

    private static final int TAMANHO_MINIMO_SEGREDO = 64;

    private static final Set<String> PERFIS_DE_ACESSO = Set.of("ROLE_ADMINISTRADOR", "ROLE_GERENTE", "ROLE_VENDEDOR",
            "ROLE_CLIENTE");

    private final GeradorJwt gerador;
    private final AnalisadorJwt analisador;
    private final ValidadorJwt validador = new ValidadorJwt();

    public ProvedorJwt(@Value("${jwt.secret}") String segredo, @Value("${jwt.expiration}") long duracao) {
        if (segredo == null || segredo.length() < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException("A propriedade jwt.secret (variável JWT_SECRET) deve ter ao menos "
                    + TAMANHO_MINIMO_SEGREDO + " caracteres");
        }
        Key chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.gerador = new GeradorJwt(chave, duracao);
        this.analisador = new AnalisadorJwt(chave);
    }

    public String proverJwt(String nomeUsuario, Collection<String> perfis) {
        List<String> perfisDeAcesso = perfis.stream()
                .filter(PERFIS_DE_ACESSO::contains)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
        return gerador.gerarJwt(nomeUsuario, perfisDeAcesso);
    }

    public boolean validarJwt(String jwt) {
        return validador.validar(analisador.obterReivindicacoes(jwt));
    }

    public String obterNomeUsuario(String jwt) {
        Claims reivindicacoes = analisador.obterReivindicacoes(jwt);
        return analisador.obterNomeUsuario(reivindicacoes);
    }
}
