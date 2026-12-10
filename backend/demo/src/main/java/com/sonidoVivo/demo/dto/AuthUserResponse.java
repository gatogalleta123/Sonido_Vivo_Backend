package com.sonidoVivo.demo.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthUserResponse {
    private String rut;
    private String nombre;
    private String apellidos;
    private String correo;
    private String rol;
    private String rolOriginal;
}
