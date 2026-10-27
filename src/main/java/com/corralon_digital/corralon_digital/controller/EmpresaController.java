package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;
import com.corralon_digital.corralon_digital.services.EmpresaServices;

@RestController
@RequestMapping("/empresas")
public class EmpresaController {
    private final EmpresaServices empresaServices;

    public EmpresaController(EmpresaServices empresaServices) {
        this.empresaServices = empresaServices;
    }

    @PostMapping
    public void guardarEmpresa(@RequestBody Empresa empresa) {
        empresaServices.guardarEmpresa(empresa);
    }

    @PutMapping("/{id}")
    public void editarEmpresa(@PathVariable Long id, @RequestParam String nombre) {
        empresaServices.editarEmpresa(id, nombre);
    }

    @DeleteMapping("/{id}")
    public void eliminarEmpresa(@PathVariable Long id) {
        empresaServices.eliminarEmpresa(id);
    }

    @GetMapping
    public List<Empresa> listarEmpresa() {
        return empresaServices.listarEmpresa();
    }

    @GetMapping("/razon-social")
    public List<Empresa> listarRazonSocial(@RequestParam String razonSocial) {
        return empresaServices.listarRazonSocial(razonSocial);
    }

    @GetMapping("/cuit")
    public List<Empresa> listarCuit(@RequestParam String cuit) {
        return empresaServices.listarCuit(cuit);
    }

    @GetMapping("/condicion-iva")
    public List<Empresa> listarCondicionIva(@RequestParam CondicionIVA condicionIva) {
        return empresaServices.listarCondicionIva(condicionIva);
    }

    @GetMapping("/tipo")
    public List<Empresa> listarTipoEmpresa(@RequestParam TipoEmpresa tipoEmpresa) {
        return empresaServices.listarTipoEmpresa(tipoEmpresa);
    }

    @GetMapping("/estado-aprobacion")
    public List<Empresa> listarEstadoAprobacion(@RequestParam EstadoAprobacion estadoAprobacion) {
        return empresaServices.listarEstadoAprobacion(estadoAprobacion);
    }
}
