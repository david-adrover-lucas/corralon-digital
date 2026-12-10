package com.corralon_digital.corralon_digital.dto.auth;

public record RegistroResponse(
        Long idUsuario,
        String email,
        String perfil,
        String estadoUsuario,
        String estadoEmpresa) {
}
