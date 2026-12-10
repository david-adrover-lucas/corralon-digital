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

import com.corralon_digital.corralon_digital.models.Rol;
import com.corralon_digital.corralon_digital.services.RolServices;

@RestController
@RequestMapping("/roles")
public class RolController {
    private final RolServices rolServices;

    public RolController(RolServices rolServices) {
        this.rolServices = rolServices;
    }

    @PostMapping
    public void guardarRol(@RequestBody Rol rol) {
        rolServices.guardarRol(rol);
    }

    @PutMapping("/{id}")
    public void editarRol(@PathVariable Long id, @RequestParam String nombre) {
        rolServices.editarRol(id, nombre);
    }

    @DeleteMapping("/{id}")
    public void eliminarRol(@PathVariable Long id) {
        rolServices.eliminarRol(id);
    }

    @GetMapping
    public List<Rol> listarRoles() {
        return rolServices.listarRoles();
    }

    @GetMapping("/nombre")
    public List<Rol> listarNombre(@RequestParam String nombre) {
        return rolServices.listarNombre(nombre);
    }
}
