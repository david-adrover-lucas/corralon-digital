package com.corralon_digital.corralon_digital.dto.auth;

public record SesionUsuarioResponse(Long id, String nombre, String email, String rol, String estado, String fotoUrl,
        String estadoEmpresa, String motivoRechazo) {}
