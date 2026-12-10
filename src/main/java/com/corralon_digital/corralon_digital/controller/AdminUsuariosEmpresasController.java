package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.admin.UsuarioEmpresaDetalleResponse;
import com.corralon_digital.corralon_digital.dto.admin.UsuarioEmpresaResumenResponse;
import com.corralon_digital.corralon_digital.services.AdminUsuariosEmpresasService;

@RestController
@RequestMapping("/admin/usuarios-empresas")
public class AdminUsuariosEmpresasController {
    private final AdminUsuariosEmpresasService service;

    public AdminUsuariosEmpresasController(AdminUsuariosEmpresasService service) {
        this.service = service;
    }

    @GetMapping
    public List<UsuarioEmpresaResumenResponse> listar(@RequestParam(required = false) String rol,
            @RequestParam(required = false) String estado, @RequestParam(required = false) String asociacion,
            @RequestParam(required = false) String q) {
        return service.listar(rol, estado, asociacion, q);
    }

    @GetMapping("/{id}")
    public UsuarioEmpresaDetalleResponse detalle(@PathVariable Long id) {
        return service.detalle(id);
    }
}
