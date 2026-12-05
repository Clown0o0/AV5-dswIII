package com.autobots.microsservicos.vendas.servico;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;

import com.autobots.microsservicos.comum.automanager.DatasAutomanager;
import com.autobots.microsservicos.comum.erro.ExcecaoApi;

public record Periodo(LocalDateTime inicio, LocalDateTime fim) {

    public static final String PADRAO_PARAMETRO = "yyyy-MM-dd";
    private static final DateTimeFormatter PARAMETRO = DateTimeFormatter.ofPattern("uuuu-MM-dd")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter RESPOSTA = DateTimeFormatter
            .ofPattern(DatasAutomanager.PADRAO_DATA_HORA.replace("yyyy", "uuuu"));

    public static Periodo de(String inicio, String fim) {
        Map<String, String> campos = new LinkedHashMap<>();
        LocalDate diaInicial = data("inicio", inicio, campos);
        LocalDate diaFinal = data("fim", fim, campos);
        if (!campos.isEmpty()) {
            throw new ExcecaoApi(HttpStatus.BAD_REQUEST, "Período inválido: informe as datas no formato " + PADRAO_PARAMETRO, campos);
        }
        if (diaInicial.isAfter(diaFinal)) {
            throw new ExcecaoApi(HttpStatus.BAD_REQUEST, "Período inválido: inicio não pode ser posterior a fim",
                    Map.of("inicio", "deve ser anterior ou igual a fim"));
        }
        return new Periodo(diaInicial.atTime(LocalTime.of(0, 0)), diaFinal.atTime(LocalTime.of(23, 59)));
    }

    public boolean contem(LocalDateTime momento) {
        return !momento.isBefore(inicio) && !momento.isAfter(fim);
    }

    public String inicioFormatado() {
        return inicio.format(RESPOSTA);
    }

    public String fimFormatado() {
        return fim.format(RESPOSTA);
    }

    private static LocalDate data(String campo, String valor, Map<String, String> campos) {
        try {
            return LocalDate.parse(valor, PARAMETRO);
        } catch (DateTimeParseException excecao) {
            campos.put(campo, "data inválida, use " + PADRAO_PARAMETRO);
            return null;
        }
    }
}
