package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CotizacionFlujoResponse(Long idCotizacion, Long idSolicitud, String nombreLista, String proveedor,
        LocalDateTime fechaRespuesta, LocalDateTime fechaExpiracion, String estado,
        BigDecimal subtotal, BigDecimal descuento, BigDecimal total, List<ItemCotizadoResponse> items) {
    public record ItemCotizadoResponse(Long idItemLista, String producto, String unidad,
            BigDecimal cantidadSolicitada, BigDecimal cantidadCotizada, BigDecimal precioUnitario,
            BigDecimal subtotal) {}
}
