package com.corralon_digital.corralon_digital.dto.auth;

public record EmpresaRegistroRequest(
        String razonSocial,
        String cuit,
        String condicionIva,
        String direccionFiscal,
        String direccionComercial,
        String representanteLegal) {
}
