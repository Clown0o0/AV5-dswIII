package com.autobots.microsservicos.comum.automanager;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import org.springframework.http.HttpStatus;

import com.autobots.microsservicos.comum.erro.ExcecaoApi;

public final class DatasAutomanager {

    public static final String PADRAO_DATA_HORA = "dd/MM/yyyy HH:mm";

    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);

    private DatasAutomanager() {
    }

    public static LocalDateTime dataHora(String texto) {
        if (texto == null) {
            throw formatoInesperado();
        }
        try {
            return LocalDateTime.parse(texto, DATA_HORA);
        } catch (DateTimeParseException excecao) {
            throw formatoInesperado();
        }
    }

    private static ExcecaoApi formatoInesperado() {
        return new ExcecaoApi(HttpStatus.SERVICE_UNAVAILABLE,
                "Resposta inesperada do AutoManager: data fora do formato " + PADRAO_DATA_HORA);
    }
}
