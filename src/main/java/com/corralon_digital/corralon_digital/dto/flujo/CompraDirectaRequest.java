package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;
import java.util.List;

public record CompraDirectaRequest(List<ItemCompra> items) {
    public record ItemCompra(Long idOferta, BigDecimal cantidad) {}
}
