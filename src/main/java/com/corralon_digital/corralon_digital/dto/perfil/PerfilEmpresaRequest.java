package com.corralon_digital.corralon_digital.dto.perfil;

import com.corralon_digital.corralon_digital.models.CondicionIVA;

public record PerfilEmpresaRequest(String razonSocial, String cuit, CondicionIVA condicionIva, String emailComercial,
        String telefonoComercial, String direccionFiscal, String direccionComercial, String representanteLegal) {}
