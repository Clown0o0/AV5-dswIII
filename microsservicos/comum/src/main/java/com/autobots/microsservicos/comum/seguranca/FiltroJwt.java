package com.autobots.microsservicos.comum.seguranca;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.List;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

public class FiltroJwt extends OncePerRequestFilter {

    public static final int TAMANHO_MINIMO_SEGREDO = 64;
    public static final String CLAIM_PERFIS = "perfis";
    private static final String PREFIXO = "Bearer ";

    private final JwtParser analisador;

    public FiltroJwt(String segredo) {
        if (segredo == null || segredo.length() < TAMANHO_MINIMO_SEGREDO) {
            throw new IllegalStateException("A propriedade jwt.secret (variável JWT_SECRET) deve ter ao menos "
                    + TAMANHO_MINIMO_SEGREDO + " caracteres e ser a mesma do AutoManager");
        }
        Key chave = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.analisador = Jwts.parserBuilder().setSigningKey(chave).build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            autenticar(cabecalho.substring(PREFIXO.length()).trim());
        }
        cadeia.doFilter(requisicao, resposta);
    }

    private void autenticar(String token) {
        try {
            Jws<Claims> jws = analisador.parseClaimsJws(token);
            if (!SignatureAlgorithm.HS512.getValue().equals(jws.getHeader().getAlgorithm())) {
                return;
            }
            Claims claims = jws.getBody();
            String usuario = claims.getSubject();
            if (usuario == null || usuario.isBlank()) {
                return;
            }
            List<?> perfis = claims.get(CLAIM_PERFIS, List.class);
            List<SimpleGrantedAuthority> autoridades = perfis == null ? List.of()
                    : perfis.stream().map(String::valueOf).filter(perfil -> perfil.startsWith("ROLE_"))
                            .map(SimpleGrantedAuthority::new).collect(Collectors.toList());
            SecurityContextHolder.getContext()
                    .setAuthentication(new UsernamePasswordAuthenticationToken(usuario, null, autoridades));
        } catch (JwtException | IllegalArgumentException excecao) {
            SecurityContextHolder.clearContext();
        }
    }
}
