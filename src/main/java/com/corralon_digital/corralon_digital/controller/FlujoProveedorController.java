package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.corralon_digital.corralon_digital.dto.flujo.CotizarSolicitudRequest;
import com.corralon_digital.corralon_digital.dto.flujo.CotizacionFlujoResponse;
import com.corralon_digital.corralon_digital.dto.flujo.SolicitudProveedorResponse;
import com.corralon_digital.corralon_digital.services.FlujoCotizacionesService;
import com.corralon_digital.corralon_digital.services.CompraDirectaService;
import com.corralon_digital.corralon_digital.dto.flujo.PedidoDirectoResponse;
import com.corralon_digital.corralon_digital.dto.panel.PanelProveedorResponse;
import com.corralon_digital.corralon_digital.services.PanelProveedorService;

@RestController
@RequestMapping("/flujo/proveedor")
public class FlujoProveedorController {
    private final FlujoCotizacionesService flujo;
    private final CompraDirectaService compras;
    private final PanelProveedorService panel;

    public FlujoProveedorController(FlujoCotizacionesService flujo, CompraDirectaService compras,
            PanelProveedorService panel) {
        this.flujo = flujo;
        this.compras = compras;
        this.panel = panel;
    }

    @GetMapping("/resumen")
    public PanelProveedorResponse resumen(@RequestParam(defaultValue = "7") int dias, Authentication auth) {
        return panel.resumen(auth.getName(), dias);
    }

    @GetMapping("/productos/estadisticas")
    public List<PanelProveedorResponse.ProductoVendido> estadisticasProductos(
            @RequestParam(defaultValue = "30") int dias, Authentication auth) {
        return panel.estadisticasProductos(auth.getName(), dias);
    }

    @GetMapping("/solicitudes")
    public List<SolicitudProveedorResponse> solicitudes(Authentication auth) {
        return flujo.solicitudesDisponibles(auth.getName());
    }

    @PostMapping("/solicitudes/{id}/cotizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public CotizacionFlujoResponse cotizar(@PathVariable Long id, @RequestBody CotizarSolicitudRequest request,
            Authentication auth) {
        return flujo.responderCotizacion(auth.getName(), id, request);
    }

    @GetMapping("/pedidos")
    public List<PedidoDirectoResponse.OrdenDirecta> pedidos(Authentication auth) {
        return compras.pedidosProveedor(auth.getName());
    }

    @PatchMapping("/pedidos/{id}/decision")
    public PedidoDirectoResponse.OrdenDirecta decidirPedido(@PathVariable Long id,
            @RequestBody DecisionPedidoRequest request, Authentication auth) {
        return compras.decidirProveedor(auth.getName(), id, request == null ? null : request.decision());
    }

    public record DecisionPedidoRequest(String decision) {}
}
