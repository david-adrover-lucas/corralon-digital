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

import com.corralon_digital.corralon_digital.models.UnidadMedida;
import com.corralon_digital.corralon_digital.services.UnidadMedidaServices;

@RestController
@RequestMapping("/unidades-medida")
public class UnidadMedidaController {
    private final UnidadMedidaServices unidadMedidaServices;

    public UnidadMedidaController(UnidadMedidaServices unidadMedidaServices) {
        this.unidadMedidaServices = unidadMedidaServices;
    }

    @PostMapping
    public void guardarUnidad(@RequestBody UnidadMedida unidad) {
        unidadMedidaServices.guardarUnidad(unidad);
    }

    @PutMapping("/{id}")
    public void editarUnidad(@PathVariable Long id, @RequestBody UnidadMedida unidad) {
        unidadMedidaServices.editarUnidad(id, unidad);
    }

    @DeleteMapping("/{id}")
    public void eliminarUnidad(@PathVariable Long id) {
        unidadMedidaServices.eliminarUnidad(id);
    }

    @GetMapping
    public List<UnidadMedida> listarUnidades() {
        return unidadMedidaServices.listarUnidades();
    }

    @GetMapping("/nombre")
    public List<UnidadMedida> listarNombre(@RequestParam String nombre) {
        return unidadMedidaServices.listarNombre(nombre);
    }
}
