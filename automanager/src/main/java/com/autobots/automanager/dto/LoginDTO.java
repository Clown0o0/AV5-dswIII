package com.autobots.automanager.dto;

import lombok.Data;
import lombok.ToString;

@Data
public class LoginDTO {

    private String nomeUsuario;

    @ToString.Exclude
    private String senha;
}
