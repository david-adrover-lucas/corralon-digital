package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.panel.NuevaPromocionRequest;
import com.corralon_digital.corralon_digital.dto.panel.PromocionProveedorResponse;
import com.corralon_digital.corralon_digital.services.PromocionProveedorService;

@RestController
@RequestMapping("/perfil/promociones")
public class PromocionProveedorController {
    private final PromocionProveedorService service;

    public PromocionProveedorController(PromocionProveedorService service) { this.service = service; }

    @GetMapping
    public List<PromocionProveedorResponse> listar(Authentication authentication) {
        return service.listar(authentication.getName());
    }

    @PostMapping
    public ResponseEntity<PromocionProveedorResponse> crear(@RequestBody NuevaPromocionRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(authentication.getName(), request));
    }

    @PatchMapping("/{id}/estado")
    public PromocionProveedorResponse cambiarEstado(@PathVariable Long id, @RequestBody EstadoPromocionRequest request,
            Authentication authentication) {
        return service.cambiarEstado(authentication.getName(), id, request == null ? null : request.activa());
    }

    public record EstadoPromocionRequest(Boolean activa) { }
}
