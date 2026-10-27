package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.CategoriaMaterial;
import com.corralon_digital.corralon_digital.repository.CategoriaMaterialRepository;

@Service
public class CategoriaMaterialServices {
    private CategoriaMaterialRepository categoriaMaterialRepository;

    public CategoriaMaterialServices(CategoriaMaterialRepository categoriaMaterialRepository){
        this.categoriaMaterialRepository = categoriaMaterialRepository;
    }

// Métodos públicos
// CRUD 
    public void guardarCategoria(CategoriaMaterial categoria) {
        CategoriaMaterial categoriaLimpia = validarCategoria(categoria);
        categoriaMaterialRepository.save(categoriaLimpia);
    }

    public void editarCategoria(Long id, CategoriaMaterial categoria) {
        CategoriaMaterial categoriaExistente = categoriaMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con el ID: " + id));

        CategoriaMaterial categoriaLimpia = validarCategoria(categoria);
        categoriaExistente.setNombre(categoriaLimpia.getNombre());
        categoriaExistente.setDescripcion(categoriaLimpia.getDescripcion());
        categoriaExistente.setCategoria_padre(categoriaLimpia.getCategoria_padre());
        categoriaMaterialRepository.save(categoriaExistente);
    }
    
    public void eliminarCategoria(Long id) {
        CategoriaMaterial categoria = categoriaMaterialRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Categoría no encontrada con el ID: " + id));
        categoriaMaterialRepository.delete(categoria);
    }

    public List<CategoriaMaterial> listarCategorias() {
        return categoriaMaterialRepository.findAll();
    }

    // Métodos personalizados
    public List<CategoriaMaterial> listarNombre(String nombre) {
        String nombreLimpio = validarString(nombre, "Nombre");
        return categoriaMaterialRepository.findByNombre(nombreLimpio);
    }

    // Métodos privados
    private CategoriaMaterial validarCategoria(CategoriaMaterial categoria) {
        if (categoria == null) {
            throw new RuntimeException("Categoría inexistente");
        }

        CategoriaMaterial categoriaLimpia = new CategoriaMaterial();
        categoriaLimpia.setNombre(validarString(categoria.getNombre(), "Nombre"));
        categoriaLimpia.setDescripcion(validarDescripcion(categoria.getDescripcion()));
        categoriaLimpia.setCategoria_padre(validarCategoriaPadre(categoria.getCategoria_padre()));
        return categoriaLimpia;
    }

    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }

    private String validarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.strip().isEmpty()) {
            return null;
        }
        return descripcion.strip();
    }

    private CategoriaMaterial validarCategoriaPadre(CategoriaMaterial categoriaPadre) {
        if (categoriaPadre == null || categoriaPadre.getId_categoria() == null) {
            return null;
        }
        return categoriaMaterialRepository.findById(categoriaPadre.getId_categoria())
                .orElseThrow(() -> new RuntimeException(
                        "Categoría padre no encontrada con el ID: " + categoriaPadre.getId_categoria()));
    }
}
