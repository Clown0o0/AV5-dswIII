package com.autobots.automanager.filtros;

import java.io.IOException;
import java.util.stream.Collectors;

import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.autobots.automanager.configuracao.RespostaErroSeguranca;
import com.autobots.automanager.dto.LoginDTO;
import com.autobots.automanager.jwt.ProvedorJwt;
import com.fasterxml.jackson.databind.ObjectMapper;

public class FiltroAutenticacao extends UsernamePasswordAuthenticationFilter {

    private static final ObjectMapper MAPEADOR = new ObjectMapper();

    private final AuthenticationManager gerenciador;
    private final ProvedorJwt provedorJwt;

    public FiltroAutenticacao(AuthenticationManager gerenciador, ProvedorJwt provedorJwt) {
        this.gerenciador = gerenciador;
        this.provedorJwt = provedorJwt;
        setFilterProcessesUrl("/login");
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest requisicao, HttpServletResponse resposta)
            throws AuthenticationException {
        if (!"POST".equals(requisicao.getMethod())) {
            throw new AuthenticationServiceException("Método não suportado no login");
        }
        LoginDTO login;
        try {
            login = MAPEADOR.readValue(requisicao.getInputStream(), LoginDTO.class);
        } catch (IOException e) {
            throw new AuthenticationServiceException("Corpo do login inválido");
        }
        String nomeUsuario = login.getNomeUsuario() == null ? "" : login.getNomeUsuario();
        String senha = login.getSenha() == null ? "" : login.getSenha();
        return gerenciador.authenticate(new UsernamePasswordAuthenticationToken(nomeUsuario, senha));
    }

    @Override
    protected void successfulAuthentication(HttpServletRequest requisicao, HttpServletResponse resposta, FilterChain cadeia,
            Authentication autenticacao) {
        String jwt = provedorJwt.proverJwt(autenticacao.getName(), autenticacao.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));
        resposta.setStatus(HttpStatus.OK.value());
        resposta.addHeader(HttpHeaders.AUTHORIZATION, "Bearer " + jwt);
    }

    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest requisicao, HttpServletResponse resposta,
            AuthenticationException falha) throws IOException {
        RespostaErroSeguranca.escrever(resposta, HttpStatus.UNAUTHORIZED, "Usuário ou senha inválidos");
    }
}
