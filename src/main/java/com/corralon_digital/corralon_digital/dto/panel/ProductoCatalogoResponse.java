package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ProductoCatalogoResponse(Long idOferta, String nombre, String descripcion, String marca,
        String categoria, String unidad, BigDecimal precio, BigDecimal stock, String proveedor,
        String razonSocial, LocalDateTime stockActualizadoEn, boolean activo, Promocion promocion) {
    public record Promocion(String descripcion, String tipoCondicion, LocalDateTime fechaFin,
            List<Tramo> tramos) { }

    public record Tramo(BigDecimal minimoCantidad, BigDecimal minimoImporte, String tipoBeneficio,
            BigDecimal valor, BigDecimal precioUnitarioPromocional) { }
}
