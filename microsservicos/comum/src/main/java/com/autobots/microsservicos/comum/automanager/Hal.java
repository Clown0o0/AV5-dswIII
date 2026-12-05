package com.autobots.microsservicos.comum.automanager;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.databind.JsonNode;

public final class Hal {

    private Hal() {
    }

    public static List<JsonNode> embutidos(JsonNode no, String relacao) {
        return itens(no.path("_embedded").path(relacao));
    }

    public static List<JsonNode> itens(JsonNode lista) {
        List<JsonNode> itens = new ArrayList<>();
        if (lista.isArray()) {
            lista.forEach(itens::add);
        }
        return itens;
    }

    public static <T> List<T> mapear(JsonNode lista, Function<JsonNode, T> conversor) {
        return itens(lista).stream().map(conversor).collect(Collectors.toList());
    }

    public static String texto(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isMissingNode() || valor.isNull() ? null : valor.asText();
    }

    public static Long id(JsonNode no) {
        return inteiro(no, "id");
    }

    public static Double decimal(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.isNumber() ? valor.asDouble() : null;
    }

    public static Long inteiro(JsonNode no, String campo) {
        JsonNode valor = no.path(campo);
        return valor.canConvertToLong() ? valor.asLong() : null;
    }

    public static List<String> textos(JsonNode no, String campo) {
        return mapear(no.path(campo), JsonNode::asText);
    }

    public static Long idDoLink(JsonNode no, String relacao) {
        String href = texto(no.path("_links").path(relacao), "href");
        if (href == null) {
            return null;
        }
        String caminho = href.replaceAll("[?#].*$", "").replaceAll("/+$", "");
        try {
            return Long.valueOf(caminho.substring(caminho.lastIndexOf('/') + 1));
        } catch (NumberFormatException excecao) {
            return null;
        }
    }
}
