package com.corralon_digital.corralon_digital.dto.flujo;

import java.math.BigDecimal;
import java.util.List;

public record PedidoDirectoResponse(Long idPedido, String estado, BigDecimal total,
        List<OrdenDirecta> ordenes) {
    public record OrdenDirecta(Long idOrden, String proveedor, String estado, boolean originadaPorCotizacion, BigDecimal total,
            List<LineaPedido> items) {}
    public record LineaPedido(Long idOferta, Long idProducto, String producto, String unidad,
            BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal subtotal,
            BigDecimal precioBaseUnitario, BigDecimal descuentoTotal, String promocionAplicada) {}
}
