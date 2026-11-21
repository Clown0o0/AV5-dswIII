package com.autobots.automanager.configuracao;

public final class Acesso {

    public static final String ADMINISTRADOR = "hasRole('ADMINISTRADOR')";
    public static final String GESTAO = "hasAnyRole('ADMINISTRADOR','GERENTE')";
    public static final String EQUIPE = "hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR')";
    public static final String TODOS = "hasAnyRole('ADMINISTRADOR','GERENTE','VENDEDOR','CLIENTE')";

    private Acesso() {
    }
}
