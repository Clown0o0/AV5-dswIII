package com.autobots.microsservicos.comum.erro;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class TratadorErros {

    @ExceptionHandler(ExcecaoApi.class)
    public ResponseEntity<ErroRespostaDTO> api(ExcecaoApi excecao) {
        return ResponseEntity.status(excecao.getStatus()).body(excecao.comoResposta());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErroRespostaDTO> tipoInvalido(MethodArgumentTypeMismatchException excecao) {
        return invalido("Parâmetro inválido: " + excecao.getName(), Map.of(excecao.getName(), "valor inválido"));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErroRespostaDTO> ausente(MissingServletRequestParameterException excecao) {
        return invalido("Parâmetro obrigatório ausente: " + excecao.getParameterName(),
                Map.of(excecao.getParameterName(), "obrigatório"));
    }

    private ResponseEntity<ErroRespostaDTO> invalido(String mensagem, Map<String, String> campos) {
        HttpStatus status = HttpStatus.BAD_REQUEST;
        return ResponseEntity.status(status).body(new ErroRespostaDTO(mensagem, status.value(), campos));
    }
}
