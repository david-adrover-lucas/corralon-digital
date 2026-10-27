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

import com.corralon_digital.corralon_digital.models.SolicitudCotizacion;
import com.corralon_digital.corralon_digital.services.SolicitudCotizacionServices;

@RestController
@RequestMapping("/solicitudes-cotizacion")
public class SolicitudCotizacionController {
    private final SolicitudCotizacionServices solicitudCotizacionServices;

    public SolicitudCotizacionController(SolicitudCotizacionServices solicitudCotizacionServices) {
        this.solicitudCotizacionServices = solicitudCotizacionServices;
    }

    @PostMapping
    public void guardarSolicitud(@RequestBody SolicitudCotizacion solicitud) {
        solicitudCotizacionServices.guardarSolicitud(solicitud);
    }

    @PutMapping("/{id}")
    public void editarSolicitud(@PathVariable Long id, @RequestBody SolicitudCotizacion solicitud) {
        solicitudCotizacionServices.editarSolicitud(id, solicitud);
    }

    @DeleteMapping("/{id}")
    public void eliminarSolicitud(@PathVariable Long id) {
        solicitudCotizacionServices.eliminarSolicitud(id);
    }

    @GetMapping
    public List<SolicitudCotizacion> listarSolicitudes() {
        return solicitudCotizacionServices.listarSolicitudes();
    }

    @GetMapping("/fecha")
    public List<SolicitudCotizacion> listarFechaSolicitud(@RequestParam LocalDateTime fechaSolicitud) {
        return solicitudCotizacionServices.listarFechaSolicitud(fechaSolicitud);
    }

    @GetMapping("/fecha-rango")
    public List<SolicitudCotizacion> listarFechaSolicitudRango(@RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta) {
        return solicitudCotizacionServices.listarFechaSolicitud(desde, hasta);
    }
}
