package com.autobots.automanager.jwt;

import java.security.Key;
import java.util.Date;
import java.util.List;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

public class GeradorJwt {

    public static final String CLAIM_PERFIS = "perfis";

    private final Key chave;
    private final long duracao;

    public GeradorJwt(Key chave, long duracao) {
        this.chave = chave;
        this.duracao = duracao;
    }

    public String gerarJwt(String nomeUsuario, List<String> perfis) {
        Date agora = new Date();
        return Jwts.builder()
                .setSubject(nomeUsuario)
                .claim(CLAIM_PERFIS, perfis)
                .setIssuedAt(agora)
                .setExpiration(new Date(agora.getTime() + duracao))
                .signWith(chave, SignatureAlgorithm.HS512)
                .compact();
    }
}
