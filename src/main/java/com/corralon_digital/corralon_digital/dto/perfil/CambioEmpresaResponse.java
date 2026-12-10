package com.corralon_digital.corralon_digital.dto.perfil;

import java.time.LocalDateTime;

import com.corralon_digital.corralon_digital.models.CondicionIVA;

public record CambioEmpresaResponse(Long id, Long idEmpresa, String solicitante, String emailSolicitante,
        String razonSocial, String cuit, CondicionIVA condicionIva, String emailComercial, String telefonoComercial,
        String direccionFiscal, String direccionComercial, String representanteLegal, LocalDateTime fechaSolicitud,
        String razonSocialActual, String cuitActual, CondicionIVA condicionIvaActual, String emailComercialActual,
        String telefonoComercialActual, String direccionFiscalActual, String direccionComercialActual,
        String representanteLegalActual) {}
