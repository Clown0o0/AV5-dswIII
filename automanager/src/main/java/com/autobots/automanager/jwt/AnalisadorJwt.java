package com.autobots.automanager.jwt;

import java.security.Key;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

public class AnalisadorJwt {

    private final Key chave;

    public AnalisadorJwt(Key chave) {
        this.chave = chave;
    }

    public Claims obterReivindicacoes(String jwt) {
        try {
            return Jwts.parserBuilder().setSigningKey(chave).build().parseClaimsJws(jwt).getBody();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public String obterNomeUsuario(Claims reivindicacoes) {
        return reivindicacoes == null ? null : reivindicacoes.getSubject();
    }
}
