package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;

public record ProductoProveedorRequest(String nombre, String descripcion, String marca, Long idCategoria,
        Long idUnidad, BigDecimal precio, BigDecimal stock) {}
