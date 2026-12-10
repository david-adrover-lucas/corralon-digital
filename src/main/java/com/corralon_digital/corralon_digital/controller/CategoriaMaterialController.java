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

import com.corralon_digital.corralon_digital.models.CategoriaMaterial;
import com.corralon_digital.corralon_digital.services.CategoriaMaterialServices;

@RestController
@RequestMapping("/categorias-material")
public class CategoriaMaterialController {
    private final CategoriaMaterialServices categoriaMaterialServices;

    public CategoriaMaterialController(CategoriaMaterialServices categoriaMaterialServices) {
        this.categoriaMaterialServices = categoriaMaterialServices;
    }

    @PostMapping
    public void guardarCategoria(@RequestBody CategoriaMaterial categoria) {
        categoriaMaterialServices.guardarCategoria(categoria);
    }

    @PutMapping("/{id}")
    public void editarCategoria(@PathVariable Long id, @RequestBody CategoriaMaterial categoria) {
        categoriaMaterialServices.editarCategoria(id, categoria);
    }

    @DeleteMapping("/{id}")
    public void eliminarCategoria(@PathVariable Long id) {
        categoriaMaterialServices.eliminarCategoria(id);
    }

    @GetMapping
    public List<CategoriaMaterial> listarCategorias() {
        return categoriaMaterialServices.listarCategorias();
    }

    @GetMapping("/nombre")
    public List<CategoriaMaterial> listarNombre(@RequestParam String nombre) {
        return categoriaMaterialServices.listarNombre(nombre);
    }
}
