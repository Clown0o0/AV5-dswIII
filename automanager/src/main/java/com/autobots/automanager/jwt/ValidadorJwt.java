package com.autobots.automanager.jwt;

import java.util.Date;

import io.jsonwebtoken.Claims;

public class ValidadorJwt {

    public boolean validar(Claims reivindicacoes) {
        if (reivindicacoes == null || reivindicacoes.getSubject() == null || reivindicacoes.getSubject().isBlank()) {
            return false;
        }
        Date expiracao = reivindicacoes.getExpiration();
        return expiracao != null && new Date().before(expiracao);
    }
}
