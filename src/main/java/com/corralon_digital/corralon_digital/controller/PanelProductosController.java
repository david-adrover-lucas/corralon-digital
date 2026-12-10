package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.panel.EstadoOfertaRequest;
import com.corralon_digital.corralon_digital.dto.panel.ActualizarInventarioOfertaRequest;
import com.corralon_digital.corralon_digital.dto.panel.ProductoPublicadoResponse;
import com.corralon_digital.corralon_digital.dto.panel.ProductoCatalogoResponse;
import com.corralon_digital.corralon_digital.dto.panel.ProductoProveedorRequest;
import com.corralon_digital.corralon_digital.services.PanelProductosService;

@RestController
public class PanelProductosController {
    private final PanelProductosService panelProductosService;

    public PanelProductosController(PanelProductosService panelProductosService) {
        this.panelProductosService = panelProductosService;
    }

    @GetMapping("/catalogo/ofertas")
    public List<ProductoCatalogoResponse> listarCatalogo() {
        return panelProductosService.listarCatalogoComprador();
    }

    @GetMapping("/perfil/ofertas")
    public List<ProductoPublicadoResponse> listarPublicaciones(Authentication authentication) {
        return panelProductosService.listarPublicacionesProveedor(authentication.getName());
    }

    @PostMapping("/perfil/ofertas")
    public ResponseEntity<ProductoPublicadoResponse> publicar(@RequestBody ProductoProveedorRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(panelProductosService.publicarProducto(authentication.getName(), request));
    }

    @PatchMapping("/perfil/ofertas/{id}")
    public ProductoPublicadoResponse cambiarEstado(@PathVariable Long id, @RequestBody EstadoOfertaRequest request,
            Authentication authentication) {
        return panelProductosService.cambiarEstadoPublicacion(authentication.getName(), id,
                request == null ? null : request.activo());
    }

    @PatchMapping("/perfil/ofertas/{id}/inventario")
    public ProductoPublicadoResponse actualizarInventario(@PathVariable Long id,
            @RequestBody ActualizarInventarioOfertaRequest request, Authentication authentication) {
        return panelProductosService.actualizarInventario(authentication.getName(), id, request);
    }

    @DeleteMapping("/perfil/ofertas/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id, Authentication authentication) {
        panelProductosService.eliminarPublicacion(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
