package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.soporte.CambiarEstadoSoporteRequest;
import com.corralon_digital.corralon_digital.dto.soporte.ConversacionSoporteResponse;
import com.corralon_digital.corralon_digital.dto.soporte.NuevaConversacionRequest;
import com.corralon_digital.corralon_digital.dto.soporte.NuevoMensajeRequest;
import com.corralon_digital.corralon_digital.services.SoporteService;

@RestController
@RequestMapping("/soporte/conversaciones")
public class SoporteController {
    private final SoporteService service;
    public SoporteController(SoporteService service) { this.service = service; }

    @GetMapping
    public List<ConversacionSoporteResponse> listar(Authentication auth) { return service.listar(auth); }

    @PostMapping
    public ConversacionSoporteResponse crear(@RequestBody NuevaConversacionRequest request, Authentication auth) {
        return service.crear(request, auth);
    }

    @GetMapping("/{id}")
    public ConversacionSoporteResponse detalle(@PathVariable Long id, Authentication auth) {
        return service.detalle(id, auth);
    }

    @PostMapping("/{id}/mensajes")
    public ConversacionSoporteResponse agregarMensaje(@PathVariable Long id,
            @RequestBody NuevoMensajeRequest request, Authentication auth) {
        return service.agregarMensaje(id, request, auth);
    }

    @PatchMapping("/{id}/estado")
    public ConversacionSoporteResponse cambiarEstado(@PathVariable Long id,
            @RequestBody CambiarEstadoSoporteRequest request, Authentication auth) {
        return service.cambiarEstado(id, request, auth);
    }
}
