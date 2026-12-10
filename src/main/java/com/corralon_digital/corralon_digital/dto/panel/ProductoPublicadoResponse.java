package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoPublicadoResponse(Long idOferta, String nombre, String descripcion, String marca,
        String categoria, String unidad, BigDecimal precio, BigDecimal stock, String proveedor,
        String razonSocial, LocalDateTime stockActualizadoEn, boolean activo) {}
