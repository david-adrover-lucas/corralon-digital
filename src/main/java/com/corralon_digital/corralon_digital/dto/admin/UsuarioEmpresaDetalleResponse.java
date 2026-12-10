package com.corralon_digital.corralon_digital.dto.admin;

import java.time.LocalDateTime;

public record UsuarioEmpresaDetalleResponse(UsuarioPersonal usuario, EmpresaComercial empresa) {
    public record UsuarioPersonal(Long idUsuario, String nombreCompleto, String email, String dni,
            String telefono, String direccion, String rol, String estado, LocalDateTime fechaRegistro) { }

    public record EmpresaComercial(Long idEmpresa, String razonSocial, String cuit, String tipoEmpresa,
            String condicionIva, String emailComercial, String telefonoComercial, String direccionFiscal,
            String direccionComercial, String representanteLegal, String estadoAprobacion,
            LocalDateTime fechaSolicitud, LocalDateTime fechaAprobacion, String motivoRechazo) { }
}
