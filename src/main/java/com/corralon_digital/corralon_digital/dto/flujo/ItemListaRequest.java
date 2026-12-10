package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;

public record ItemListaRequest(Long idProducto, String nombreProducto, Long idUnidad,
        BigDecimal cantidad, String observaciones) {}
