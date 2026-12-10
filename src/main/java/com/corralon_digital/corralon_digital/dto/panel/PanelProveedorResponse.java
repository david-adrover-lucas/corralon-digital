package com.corralon_digital.corralon_digital.dto.panel;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PanelProveedorResponse(Metricas metricas, List<VentaDiaria> ventasDiarias,
        List<CompradorFrecuente> compradoresFrecuentes, List<ProductoVendido> masVendidos,
        List<ProductoVendido> menosVendidos) {
    public record Metricas(BigDecimal ventasConfirmadas, long pedidosConfirmados, long pedidosPendientes,
            long productosActivos, long productosPausados) { }

    public record VentaDiaria(LocalDate fecha, long pedidos, BigDecimal monto) { }

    public record CompradorFrecuente(Long idUsuario, String nombre, String empresa,
            long pedidos, BigDecimal montoComprado) { }

    public record ProductoVendido(Long idOferta, Long idProducto, String nombre, String marca,
            String unidad, BigDecimal unidadesVendidas, long pedidos, BigDecimal montoVendido,
            boolean activo) { }
}
