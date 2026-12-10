package com.corralon_digital.corralon_digital.dto.admin;

import java.time.LocalDateTime;

public record UsuarioEmpresaResumenResponse(
        Long idUsuario,
        String nombreCompleto,
        String email,
        String rol,
        String estado,
        LocalDateTime fechaRegistro,
        boolean tieneEmpresa,
        String razonSocial,
        String estadoAprobacionEmpresa) {
}
