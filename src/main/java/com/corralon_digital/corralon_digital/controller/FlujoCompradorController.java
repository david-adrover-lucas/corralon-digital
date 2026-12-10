package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.corralon_digital.corralon_digital.dto.flujo.*;
import com.corralon_digital.corralon_digital.services.FlujoCotizacionesService;

@RestController
@RequestMapping("/flujo/comprador")
public class FlujoCompradorController {
    private final FlujoCotizacionesService flujo;
    private final com.corralon_digital.corralon_digital.services.CompraDirectaService compras;

    public FlujoCompradorController(FlujoCotizacionesService flujo,
            com.corralon_digital.corralon_digital.services.CompraDirectaService compras) {
        this.flujo = flujo;
        this.compras = compras;
    }

    @GetMapping("/listas")
    public List<ListaMaterialResponse> misListas(Authentication auth) { return flujo.misListas(auth.getName()); }

    @PostMapping("/listas")
    @ResponseStatus(HttpStatus.CREATED)
    public ListaMaterialResponse crearLista(@RequestBody ListaMaterialRequest request, Authentication auth) {
        return flujo.crearLista(auth.getName(), request);
    }

    @PostMapping("/listas/{id}/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ItemListaResponse agregarItem(@PathVariable Long id, @RequestBody ItemListaRequest request, Authentication auth) {
        return flujo.agregarItem(auth.getName(), id, request);
    }

    @DeleteMapping("/listas/{id}/items/{itemId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarItem(@PathVariable Long id, @PathVariable Long itemId, Authentication auth) {
        flujo.eliminarItem(auth.getName(), id, itemId);
    }

    @DeleteMapping("/listas/{id}/publicacion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPublicacion(@PathVariable Long id, Authentication auth) {
        flujo.eliminarPublicacion(auth.getName(), id);
    }

    @PostMapping("/listas/{id}/solicitar-cotizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudProveedorResponse solicitar(@PathVariable Long id, Authentication auth) {
        return flujo.solicitarCotizaciones(auth.getName(), id);
    }

    @GetMapping("/cotizaciones")
    public List<CotizacionFlujoResponse> misCotizaciones(Authentication auth) { return flujo.misCotizaciones(auth.getName()); }

    @PatchMapping("/cotizaciones/{id}/decision")
    public CotizacionFlujoResponse decidir(@PathVariable Long id, @RequestBody DecisionRequest request, Authentication auth) {
        return flujo.decidirCotizacion(auth.getName(), id, request == null ? null : request.decision());
    }

    @PostMapping("/compras-directas")
    @ResponseStatus(HttpStatus.CREATED)
    public com.corralon_digital.corralon_digital.dto.flujo.PedidoDirectoResponse comprar(
            @RequestBody CompraDirectaRequest request, Authentication auth) {
        return compras.comprar(auth.getName(), request);
    }

    @GetMapping("/pedidos")
    public List<com.corralon_digital.corralon_digital.dto.flujo.PedidoDirectoResponse> pedidos(Authentication auth) {
        return compras.misPedidos(auth.getName());
    }

    @PatchMapping("/pedidos/{idOrden}/cancelar")
    public com.corralon_digital.corralon_digital.dto.flujo.PedidoDirectoResponse.OrdenDirecta cancelar(
            @PathVariable Long idOrden, Authentication auth) {
        return compras.cancelarComprador(auth.getName(), idOrden);
    }

    public record DecisionRequest(String decision) {}
}
