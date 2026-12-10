package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record NuevaPromocionRequest(Long idOferta, String tipoCondicion, String descripcion,
        LocalDateTime fechaInicio, LocalDateTime fechaFin, List<TramoRequest> tramos) {
    public record TramoRequest(BigDecimal minimoCantidad, BigDecimal minimoImporte,
            String tipoBeneficio, BigDecimal valor) { }
}
