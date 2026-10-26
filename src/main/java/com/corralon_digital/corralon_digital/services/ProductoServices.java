package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Producto;
import com.corralon_digital.corralon_digital.repository.ProductoRepository;

@Service
public class ProductoServices {
    private final ProductoRepository productoRepository;

    public ProductoServices(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    // Métodos públicos
    // CRUD
    public void guardarProducto(Producto producto) {
        Producto productoLimpio = validarProducto(producto);
        productoRepository.save(productoLimpio);
    }

    public void editarProducto(Long id, Producto producto) {
        Producto productoExistente = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con el ID: " + id));
        Producto productoLimpio = validarProducto(producto);
        productoExistente.setNombre(productoLimpio.getNombre());
        productoExistente.setDescripcion(productoLimpio.getDescripcion());
        productoExistente.setMarca(productoLimpio.getMarca());
        productoExistente.setCategoria(productoLimpio.getCategoria());
        productoExistente.setUnidad(productoLimpio.getUnidad());
        productoRepository.save(productoExistente);
    }

    public void eliminarProducto(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado con el ID: " + id));
        productoRepository.delete(producto);
    }

    public List<Producto> listarProductos() {
        return productoRepository.findAll();
    }

    // Métodos personalizados
    public List<Producto> listarMarca(String marca) {
        return productoRepository.findByMarca(validarString(marca, "Marca"));
    }

    // Métodos privados
    private Producto validarProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Producto inexistente");
        }
        if (producto.getCategoria() == null) {
            throw new IllegalArgumentException("Ingrese categoría");
        }
        if (producto.getUnidad() == null) {
            throw new IllegalArgumentException("Ingrese unidad de medida");
        }
        Producto productoLimpio = new Producto();
        productoLimpio.setNombre(validarString(producto.getNombre(), "Nombre"));
        productoLimpio.setDescripcion(validarOpcional(producto.getDescripcion()));
        productoLimpio.setMarca(validarString(producto.getMarca(), "Marca"));
        productoLimpio.setCategoria(producto.getCategoria());
        productoLimpio.setUnidad(producto.getUnidad());
        return productoLimpio;
    }

    private String validarString(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Ingrese " + campo);
        }
        return valor.strip();
    }

    private String validarOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.strip();
    }
}
