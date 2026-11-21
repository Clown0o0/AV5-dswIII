package com.autobots.automanager.filtros;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import com.autobots.automanager.jwt.ProvedorJwt;

public class FiltroAutorizacao extends OncePerRequestFilter {

    private static final String PREFIXO = "Bearer ";

    private final ProvedorJwt provedorJwt;
    private final UserDetailsService servico;

    public FiltroAutorizacao(ProvedorJwt provedorJwt, UserDetailsService servico) {
        this.provedorJwt = provedorJwt;
        this.servico = servico;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia)
            throws ServletException, IOException {
        String cabecalho = requisicao.getHeader(HttpHeaders.AUTHORIZATION);
        if (cabecalho != null && cabecalho.startsWith(PREFIXO)) {
            String jwt = cabecalho.substring(PREFIXO.length()).trim();
            if (provedorJwt.validarJwt(jwt)) {
                autenticar(requisicao, provedorJwt.obterNomeUsuario(jwt));
            }
        }
        cadeia.doFilter(requisicao, resposta);
    }

    private void autenticar(HttpServletRequest requisicao, String nomeUsuario) {
        try {
            UserDetails usuario = servico.loadUserByUsername(nomeUsuario);
            if (!usuario.isEnabled()) {
                return;
            }
            UsernamePasswordAuthenticationToken autenticacao = new UsernamePasswordAuthenticationToken(usuario, null,
                    usuario.getAuthorities());
            autenticacao.setDetails(new WebAuthenticationDetailsSource().buildDetails(requisicao));
            SecurityContextHolder.getContext().setAuthentication(autenticacao);
        } catch (UsernameNotFoundException e) {
            SecurityContextHolder.clearContext();
        }
    }
}
