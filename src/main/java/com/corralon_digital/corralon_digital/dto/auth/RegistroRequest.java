package com.corralon_digital.corralon_digital.dto.auth;

public record RegistroRequest(
        String perfil,
        String nombreCompleto,
        String email,
        String contrasena,
        String dni,
        String direccion,
        String telefono,
        EmpresaRegistroRequest empresa) {
}
