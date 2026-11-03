package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.SolicitudCotizacion;
import com.corralon_digital.corralon_digital.repository.SolicitudCotizacionRepository;

@Service
public class SolicitudCotizacionServices {
    private SolicitudCotizacionRepository solicitudCotizacionRepository;
    public SolicitudCotizacionServices(SolicitudCotizacionRepository solicitudCotizacionRepository) {
        this.solicitudCotizacionRepository = solicitudCotizacionRepository;
    }

// Métodos públicos
// // CRUD
    public void guardarSolicitud(SolicitudCotizacion solicitud) {
        SolicitudCotizacion solicitudLimpia = validarSolicitud(solicitud);
        if (solicitudLimpia.getFechaSolicitud() == null) {
            solicitudLimpia.setFechaSolicitud(LocalDateTime.now());
        }
        solicitudCotizacionRepository.save(solicitudLimpia);
    }
    public void editarSolicitud(Long id, SolicitudCotizacion solicitud) {
        SolicitudCotizacion solicitudExistente = solicitudCotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud de cotización no encontrada con el ID: " + id));
        SolicitudCotizacion solicitudLimpia = validarSolicitud(solicitud);
        solicitudExistente.setLista(solicitudLimpia.getLista());
        solicitudExistente.setUsuarioComprador(solicitudLimpia.getUsuarioComprador());
        solicitudCotizacionRepository.save(solicitudExistente);
    }
    public void eliminarSolicitud(Long id) {
        SolicitudCotizacion solicitud = solicitudCotizacionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Solicitud de cotización no encontrada con el ID: " + id));
        solicitudCotizacionRepository.delete(solicitud);
    }
    public List<SolicitudCotizacion> listarSolicitudes() {
        return solicitudCotizacionRepository.findAll();
    }
// Métodos personalizados
    public List<SolicitudCotizacion> listarFechaSolicitud(LocalDateTime fechaSolicitud) {
        if (fechaSolicitud == null) {
            throw new RuntimeException("Ingrese fecha de solicitud");
        }
        return solicitudCotizacionRepository.findByFechaSolicitud(fechaSolicitud);
    }
    public List<SolicitudCotizacion> listarFechaSolicitud(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
        return solicitudCotizacionRepository.findByFechaSolicitudBetween(desde, hasta);
    }
    // Métodos privados
    private SolicitudCotizacion validarSolicitud(SolicitudCotizacion solicitud) {
        if (solicitud == null) {
            throw new RuntimeException("Solicitud de cotización inexistente");
        }
        SolicitudCotizacion solicitudLimpia = new SolicitudCotizacion();
        if (solicitud.getLista() == null) {
            throw new RuntimeException("Ingrese lista de materiales");
        }
        solicitudLimpia.setLista(solicitud.getLista());
        if (solicitud.getUsuarioComprador() == null) {
            throw new RuntimeException("Ingrese usuario comprador");
        }
        solicitudLimpia.setUsuarioComprador(solicitud.getUsuarioComprador());
        solicitudLimpia.setFechaSolicitud(solicitud.getFechaSolicitud());
        return solicitudLimpia;
    }
}
