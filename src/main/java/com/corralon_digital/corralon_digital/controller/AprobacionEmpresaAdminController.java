package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.perfil.EmpresaPendienteResponse;
import com.corralon_digital.corralon_digital.dto.perfil.ResolverCambioEmpresaRequest;
import com.corralon_digital.corralon_digital.services.AprobacionEmpresaService;

@RestController
@RequestMapping("/admin/empresas-pendientes")
public class AprobacionEmpresaAdminController {
    private final AprobacionEmpresaService aprobacionEmpresaService;

    public AprobacionEmpresaAdminController(AprobacionEmpresaService aprobacionEmpresaService) {
        this.aprobacionEmpresaService = aprobacionEmpresaService;
    }

    @GetMapping
    public List<EmpresaPendienteResponse> listarPendientes() {
        return aprobacionEmpresaService.listarPendientes();
    }

    @PostMapping("/{id}/resolver")
    public ResponseEntity<Void> resolver(@PathVariable Long id, @RequestBody ResolverCambioEmpresaRequest request,
            Authentication authentication) {
        aprobacionEmpresaService.resolver(id, authentication.getName(), request.decision(), request.motivo());
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
