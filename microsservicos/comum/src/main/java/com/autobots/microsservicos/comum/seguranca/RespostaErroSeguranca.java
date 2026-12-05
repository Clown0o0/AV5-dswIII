package com.autobots.microsservicos.comum.seguranca;

import java.io.IOException;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import com.autobots.microsservicos.comum.erro.ErroRespostaDTO;
import com.fasterxml.jackson.databind.ObjectMapper;

public class RespostaErroSeguranca implements AuthenticationEntryPoint, AccessDeniedHandler {

    public static final String NAO_AUTENTICADO = "Autenticação necessária: informe um token JWT válido no header Authorization";
    public static final String ACESSO_NEGADO = "Acesso negado: o perfil do usuário não permite esta operação";

    private static final ObjectMapper MAPEADOR = new ObjectMapper();

    @Override
    public void commence(HttpServletRequest requisicao, HttpServletResponse resposta, AuthenticationException excecao)
            throws IOException {
        escrever(resposta, HttpStatus.UNAUTHORIZED, NAO_AUTENTICADO);
    }

    @Override
    public void handle(HttpServletRequest requisicao, HttpServletResponse resposta, AccessDeniedException excecao)
            throws IOException {
        escrever(resposta, HttpStatus.FORBIDDEN, ACESSO_NEGADO);
    }

    private static void escrever(HttpServletResponse resposta, HttpStatus status, String mensagem) throws IOException {
        resposta.setStatus(status.value());
        resposta.setCharacterEncoding("UTF-8");
        resposta.setContentType(MediaType.APPLICATION_JSON_VALUE);
        MAPEADOR.writeValue(resposta.getWriter(), new ErroRespostaDTO(mensagem, status.value()));
    }
}
