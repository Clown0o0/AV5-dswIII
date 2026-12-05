package com.autobots.microsservicos.comum.teste;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

public final class TokensTeste {

    public static final String SEGREDO = "segredo-de-teste-dos-microsservicos-sem-uso-real-0123456789abcdefghijklmnopqrstuvwxyz";
    public static final String OUTRO_SEGREDO = "outro-segredo-de-teste-diferente-do-configurado-0123456789abcdefghijklmnopqrstuvwxyz";
    private static final long DEZ_MINUTOS = 600000L;

    private TokensTeste() {
    }

    public static String token(String usuario, String... perfis) {
        return assinar(SEGREDO, SignatureAlgorithm.HS512, usuario, futuro(), perfis);
    }

    public static String comOutroSegredo(String usuario, String... perfis) {
        return assinar(OUTRO_SEGREDO, SignatureAlgorithm.HS512, usuario, futuro(), perfis);
    }

    public static String expirado(String usuario, String... perfis) {
        return assinar(SEGREDO, SignatureAlgorithm.HS512, usuario, new Date(System.currentTimeMillis() - DEZ_MINUTOS),
                perfis);
    }

    public static String comAlgoritmoHs256(String usuario, String... perfis) {
        return assinar(SEGREDO, SignatureAlgorithm.HS256, usuario, futuro(), perfis);
    }

    private static Date futuro() {
        return new Date(System.currentTimeMillis() + DEZ_MINUTOS);
    }

    private static String assinar(String segredo, SignatureAlgorithm algoritmo, String usuario, Date expiracao,
            String... perfis) {
        return Jwts.builder()
                .setSubject(usuario)
                .claim("perfis", List.of(perfis))
                .setIssuedAt(new Date(expiracao.getTime() - 2 * DEZ_MINUTOS))
                .setExpiration(expiracao)
                .signWith(Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8)), algoritmo)
                .compact();
    }
}
