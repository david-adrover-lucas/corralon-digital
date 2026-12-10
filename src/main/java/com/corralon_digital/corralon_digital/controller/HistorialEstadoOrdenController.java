package com.corralon_digital.corralon_digital.controller;

import java.time.LocalDateTime;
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

import com.corralon_digital.corralon_digital.models.HistorialEstadoOrden;
import com.corralon_digital.corralon_digital.services.HistorialEstadoOrdenServices;

@RestController
@RequestMapping("/historial-estado-orden")
public class HistorialEstadoOrdenController {
    private final HistorialEstadoOrdenServices historialEstadoOrdenServices;

    public HistorialEstadoOrdenController(HistorialEstadoOrdenServices historialEstadoOrdenServices) {
        this.historialEstadoOrdenServices = historialEstadoOrdenServices;
    }

    @PostMapping
    public void guardarHistorial(@RequestBody HistorialEstadoOrden historial) {
        historialEstadoOrdenServices.guardarHistorial(historial);
    }

    @PutMapping("/{id}")
    public void editarHistorial(@PathVariable Long id, @RequestBody HistorialEstadoOrden historial) {
        historialEstadoOrdenServices.editarHistorial(id, historial);
    }

    @DeleteMapping("/{id}")
    public void eliminarHistorial(@PathVariable Long id) {
        historialEstadoOrdenServices.eliminarHistorial(id);
    }

    @GetMapping
    public List<HistorialEstadoOrden> listarHistoriales() {
        return historialEstadoOrdenServices.listarHistoriales();
    }

    @GetMapping("/estado")
    public List<HistorialEstadoOrden> listarEstado(@RequestParam String estado) {
        return historialEstadoOrdenServices.listarEstado(estado);
    }

    @GetMapping("/fecha")
    public List<HistorialEstadoOrden> listarFechaHora(@RequestParam LocalDateTime fechaHora) {
        return historialEstadoOrdenServices.listarFechaHora(fechaHora);
    }

    @GetMapping("/fecha-rango")
    public List<HistorialEstadoOrden> listarFechaHoraRango(@RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta) {
        return historialEstadoOrdenServices.listarFechaHora(desde, hasta);
    }
}
