package com.corralon_digital.corralon_digital.dto.perfil;

public record PerfilPersonalResponse(Long id, String nombreCompleto, String email, String telefono, String dni,
        String direccion, String fotoUrl, String rol) {}
