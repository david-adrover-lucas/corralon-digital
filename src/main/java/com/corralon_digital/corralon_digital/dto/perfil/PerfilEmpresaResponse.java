package com.corralon_digital.corralon_digital.dto.perfil;

import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;

public record PerfilEmpresaResponse(Long idEmpresa, String razonSocial, String cuit, CondicionIVA condicionIva,
        String emailComercial, String telefonoComercial, String direccionFiscal, String direccionComercial,
        String representanteLegal, TipoEmpresa tipoEmpresa, EstadoAprobacion estadoAprobacion,
        EstadoAprobacion estadoUltimaSolicitud, String motivoUltimaSolicitud) {}
