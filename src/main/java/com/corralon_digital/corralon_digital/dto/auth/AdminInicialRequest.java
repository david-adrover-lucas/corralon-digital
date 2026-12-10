package com.corralon_digital.corralon_digital.dto.auth;

public record AdminInicialRequest(String nombreCompleto, String email, String contrasena, String dni,
        String telefono, String direccion) {}
