package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;
import java.util.List;

public record CotizarSolicitudRequest(Integer horasValidez, List<ItemCotizadoRequest> items) {
    public record ItemCotizadoRequest(Long idItemLista, BigDecimal cantidadCotizada, BigDecimal precioUnitario) {}
}
