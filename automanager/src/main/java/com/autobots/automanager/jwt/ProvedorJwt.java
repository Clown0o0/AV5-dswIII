package com.autobots.automanager.jwt;

import java.nio.charset.StandardCharsets;
import java.security.Key;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;

@Component
public class ProvedorJwt {

    private static final int TAMANHO_MINIMO_SEGREDO = 64;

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

    public String proverJwt(String nomeUsuario) {
        return gerador.gerarJwt(nomeUsuario);
    }

    public boolean validarJwt(String jwt) {
        return validador.validar(analisador.obterReivindicacoes(jwt));
    }

    public String obterNomeUsuario(String jwt) {
        Claims reivindicacoes = analisador.obterReivindicacoes(jwt);
        return analisador.obterNomeUsuario(reivindicacoes);
    }
}
