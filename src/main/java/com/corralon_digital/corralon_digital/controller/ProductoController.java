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

import com.corralon_digital.corralon_digital.models.Producto;
import com.corralon_digital.corralon_digital.services.ProductoServices;

@RestController
@RequestMapping("/productos")
public class ProductoController {
    private final ProductoServices productoServices;

    public ProductoController(ProductoServices productoServices) {
        this.productoServices = productoServices;
    }

    @PostMapping
    public void guardarProducto(@RequestBody Producto producto) {
        productoServices.guardarProducto(producto);
    }

    @PutMapping("/{id}")
    public void editarProducto(@PathVariable Long id, @RequestBody Producto producto) {
        productoServices.editarProducto(id, producto);
    }

    @DeleteMapping("/{id}")
    public void eliminarProducto(@PathVariable Long id) {
        productoServices.eliminarProducto(id);
    }

    @GetMapping
    public List<Producto> listarProductos() {
        return productoServices.listarProductos();
    }

    @GetMapping("/marca")
    public List<Producto> listarMarca(@RequestParam String marca) {
        return productoServices.listarMarca(marca);
    }
}
