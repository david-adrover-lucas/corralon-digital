package com.corralon_digital.corralon_digital.dto.perfil;

import java.time.LocalDateTime;

import com.corralon_digital.corralon_digital.models.TipoEmpresa;

public record EmpresaPendienteResponse(Long idEmpresa, String razonSocial, String cuit, String representanteLegal,
        String nombreSolicitante, String emailSolicitante, TipoEmpresa tipoEmpresa, LocalDateTime fechaSolicitud) {}
