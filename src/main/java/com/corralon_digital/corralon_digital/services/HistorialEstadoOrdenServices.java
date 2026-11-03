package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.HistorialEstadoOrden;
import com.corralon_digital.corralon_digital.repository.HistorialEstadoOrdenRepository;

@Service
public class HistorialEstadoOrdenServices {
    private HistorialEstadoOrdenRepository historialEstadoOrdenRepository;
    public HistorialEstadoOrdenServices(HistorialEstadoOrdenRepository historialEstadoOrdenRepository) {
        this.historialEstadoOrdenRepository = historialEstadoOrdenRepository;
    }
  // Métodos públicos
    // CRUD
    public void guardarHistorial(HistorialEstadoOrden historial) {
        HistorialEstadoOrden historialLimpio = validarHistorial(historial);
        if (historialLimpio.getFechaHora() == null) {
            historialLimpio.setFechaHora(LocalDateTime.now());
        }
        historialEstadoOrdenRepository.save(historialLimpio);
    }
    public void editarHistorial(Long id, HistorialEstadoOrden historial) {
        HistorialEstadoOrden historialExistente = historialEstadoOrdenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Historial no encontrado con el ID: " + id));
                HistorialEstadoOrden historialLimpio = validarHistorial(historial);
        historialExistente.setOrden(historialLimpio.getOrden());
        historialExistente.setEstado(historialLimpio.getEstado());
        historialExistente.setObservacion(historialLimpio.getObservacion());
        historialEstadoOrdenRepository.save(historialExistente);
    }
    public void eliminarHistorial(Long id) {
        HistorialEstadoOrden historial = historialEstadoOrdenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Historial no encontrado con el ID: " + id));
        historialEstadoOrdenRepository.delete(historial);
    }
    public List<HistorialEstadoOrden> listarHistoriales() {
        return historialEstadoOrdenRepository.findAll();
    }
// Métodos personalizados
    public List<HistorialEstadoOrden> listarEstado(String estado) {
        return historialEstadoOrdenRepository.findByEstado(validarString(estado, "Estado"));
    }
    public List<HistorialEstadoOrden> listarFechaHora(LocalDateTime fechaHora) {
        if (fechaHora == null) {
            throw new RuntimeException("Ingrese fecha y hora");
        }
        return historialEstadoOrdenRepository.findByFechaHora(fechaHora);
    }
    public List<HistorialEstadoOrden> listarFechaHora(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
        return historialEstadoOrdenRepository.findByFechaHoraBetween(desde, hasta);
    }
 // Métodos privados
    private HistorialEstadoOrden validarHistorial(HistorialEstadoOrden historial) {
        if (historial == null) {
            throw new RuntimeException("Historial inexistente");
        }
        HistorialEstadoOrden historialLimpio = new HistorialEstadoOrden();
        if (historial.getOrden() == null) {
            throw new RuntimeException("Ingrese orden");
        }
        historialLimpio.setOrden(historial.getOrden());
        historialLimpio.setEstado(validarString(historial.getEstado(), "Estado").toLowerCase());
        historialLimpio.setFechaHora(historial.getFechaHora());
        historialLimpio.setObservacion(validarOpcional(historial.getObservacion()));
        return historialLimpio;
    }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private String validarOpcional(String valor) {
        if (valor == null || valor.strip().isEmpty()) {
            return null;
        }
        return valor.strip();
    }
}
