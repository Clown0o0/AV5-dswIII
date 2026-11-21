package com.autobots.automanager.jwt;

import java.security.Key;
import java.util.Date;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

public class GeradorJwt {

    private final Key chave;
    private final long duracao;

    public GeradorJwt(Key chave, long duracao) {
        this.chave = chave;
        this.duracao = duracao;
    }

    public String gerarJwt(String nomeUsuario) {
        Date agora = new Date();
        return Jwts.builder()
                .setSubject(nomeUsuario)
                .setIssuedAt(agora)
                .setExpiration(new Date(agora.getTime() + duracao))
                .signWith(chave, SignatureAlgorithm.HS512)
                .compact();
    }
}
