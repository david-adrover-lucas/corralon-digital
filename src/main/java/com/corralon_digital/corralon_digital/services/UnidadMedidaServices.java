package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.UnidadMedida;
import com.corralon_digital.corralon_digital.repository.UnidadMedidaRepository;

@Service
public class UnidadMedidaServices {
    private final UnidadMedidaRepository unidadMedidaRepository;

    public UnidadMedidaServices(UnidadMedidaRepository unidadMedidaRepository) {
        this.unidadMedidaRepository = unidadMedidaRepository;
    }

// Métodos públicos
// CRUD

    public void guardarUnidad(UnidadMedida unidad) {
        UnidadMedida unidadLimpia = limpiarUnidad(unidad);                       // línea 22 corregida
        unidadMedidaRepository.save(unidadLimpia);
    }

    public void editarUnidad(Long id, UnidadMedida unidad) {
        UnidadMedida unidadExistente = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada con el ID: " + id));
        UnidadMedida unidadLimpia = limpiarUnidad(unidad);                       // línea 28 corregida
        unidadExistente.setNombre(unidadLimpia.getNombre());
        unidadExistente.setAbreviatura(unidadLimpia.getAbreviatura());
        unidadMedidaRepository.save(unidadExistente);
    }

    public void eliminarUnidad(Long id) {
        UnidadMedida unidad = unidadMedidaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Unidad de medida no encontrada con el ID: " + id));
        unidadMedidaRepository.delete(unidad);
    }

    public List<UnidadMedida> listarUnidades() {
        return unidadMedidaRepository.findAll();
    }

// Métodos personalizados
    public List<UnidadMedida> listarNombre(String nombre) {
        return unidadMedidaRepository.findByNombre(validarString(nombre, "Nombre")); // línea 43 ahora compila
    }

// Métodos privados

    private UnidadMedida limpiarUnidad(UnidadMedida unidad) {
        if (unidad == null) {
            throw new IllegalArgumentException("La unidad de medida no puede ser nula");
        }
        UnidadMedida limpia = new UnidadMedida();
        limpia.setNombre(validarString(unidad.getNombre(), "Nombre"));
        limpia.setAbreviatura(validarString(unidad.getAbreviatura(), "Abreviatura"));
        return limpia;
    }

    private String validarString(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío");
        }
        return valor.trim();
    }
}
