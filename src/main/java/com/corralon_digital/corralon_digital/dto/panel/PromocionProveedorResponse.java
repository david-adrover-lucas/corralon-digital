package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record PromocionProveedorResponse(Long idPromocion, Long idOferta, String nombreProducto,
        String marca, String unidad, BigDecimal precioBase, BigDecimal stock, boolean publicacionActiva,
        String tipoCondicion, String descripcion, LocalDateTime fechaInicio, LocalDateTime fechaFin,
        boolean activa, String estado, List<TramoResponse> tramos) {
    public record TramoResponse(BigDecimal minimoCantidad, BigDecimal minimoImporte,
            String tipoBeneficio, BigDecimal valor) { }
}
