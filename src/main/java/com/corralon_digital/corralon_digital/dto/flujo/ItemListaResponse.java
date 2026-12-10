package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;

public record ItemListaResponse(Long idItemLista, Long idProducto, String producto, String marca,
        String categoria, String unidad, BigDecimal cantidad, String observaciones) {}
