package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.CotizacionProveedor;
import com.corralon_digital.corralon_digital.repository.CotizacionProveedorRepository;

@Service
public class CotizacionProveedorServices {
    private CotizacionProveedorRepository cotizacionProveedorRepository;
    public CotizacionProveedorServices(CotizacionProveedorRepository cotizacionProveedorRepository) {
        this.cotizacionProveedorRepository = cotizacionProveedorRepository;
    }
// Métodos públicos
    // CRUD
    public void guardarCotizacion(CotizacionProveedor cotizacion) {
        cotizacionProveedorRepository.save(validarCotizacion(cotizacion));
    }
    public void editarCotizacion(Long id, CotizacionProveedor cotizacion) {
        CotizacionProveedor cotizacionExistente = cotizacionProveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada con el ID: " + id));
        CotizacionProveedor cotizacionLimpia = validarCotizacion(cotizacion);
        cotizacionExistente.setSolicitud(cotizacionLimpia.getSolicitud());
        cotizacionExistente.setEmpresaProveedor(cotizacionLimpia.getEmpresaProveedor());
        cotizacionExistente.setBeneficio(cotizacionLimpia.getBeneficio());
        cotizacionExistente.setHoras_validez(cotizacionLimpia.getHoras_validez());
        cotizacionExistente.setFecha_expiracion(cotizacionLimpia.getFecha_expiracion());
        cotizacionExistente.setSubtotal(cotizacionLimpia.getSubtotal());
        cotizacionExistente.setMonto_descuento(cotizacionLimpia.getMonto_descuento());
        cotizacionExistente.setTotal(cotizacionLimpia.getTotal());
        cotizacionExistente.setEstado(cotizacionLimpia.getEstado());
        cotizacionProveedorRepository.save(cotizacionExistente);
    }
    public void eliminarCotizacion(Long id) {
        CotizacionProveedor cotizacion = cotizacionProveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada con el ID: " + id));
        cotizacionProveedorRepository.delete(cotizacion);
    }
    public List<CotizacionProveedor> listarCotizaciones() {
        return cotizacionProveedorRepository.findAll();
    }
    // Métodos personalizados
    public List<CotizacionProveedor> listarHorasValidez(Integer horasValidez) {
        return cotizacionProveedorRepository.findByHorasValidez(validarEntero(horasValidez, "Horas de validez"));
    }
    public List<CotizacionProveedor> listarFechaExpiracion(LocalDateTime fechaExpiracion) {
        if (fechaExpiracion == null) {
            throw new RuntimeException("Ingrese fecha de expiración");
        }
        return cotizacionProveedorRepository.findByFechaExpiracion(fechaExpiracion);
    }
    public List<CotizacionProveedor> listarFechaExpiracion(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
        return cotizacionProveedorRepository.findByFechaExpiracion(desde, hasta);
    }
    public List<CotizacionProveedor> listarSubtotal(BigDecimal subtotal) {
        return cotizacionProveedorRepository.findBySubtotal(validarMonto(subtotal, "Subtotal"));
    }
    public List<CotizacionProveedor> listarMontoDescuento(BigDecimal montoDescuento) {
        return cotizacionProveedorRepository.findByMontoDescuento(validarMonto(montoDescuento, "Monto de descuento"));
    }
    public List<CotizacionProveedor> listarTotal(BigDecimal total) {
        return cotizacionProveedorRepository.findByTotal(validarMonto(total, "Total"));
    }
    public List<CotizacionProveedor> listarEstado(String estado) {
        return cotizacionProveedorRepository.findByEstado(validarString(estado, "Estado"));
    }
    // Métodos privados
    private CotizacionProveedor validarCotizacion(CotizacionProveedor cotizacion) {
        if (cotizacion == null) {
            throw new RuntimeException("Cotización inexistente");
        }
        CotizacionProveedor cotizacionLimpia = new CotizacionProveedor();
        if (cotizacion.getSolicitud() == null) {
            throw new RuntimeException("Ingrese solicitud");
        }
        cotizacionLimpia.setSolicitud(cotizacion.getSolicitud());
        if (cotizacion.getEmpresaProveedor() == null) {
            throw new RuntimeException("Ingrese empresa proveedora");
        }
        cotizacionLimpia.setEmpresaProveedor(cotizacion.getEmpresaProveedor());
        cotizacionLimpia.setBeneficio(cotizacion.getBeneficio());
        cotizacionLimpia.setHoras_validez(validarEntero(cotizacion.getHoras_validez(), "Horas de validez"));
        if (cotizacion.getFecha_expiracion() == null) {
            cotizacionLimpia.setFecha_expiracion(LocalDateTime.now().plusHours(cotizacionLimpia.getHoras_validez()));
        } else {
            cotizacionLimpia.setFecha_expiracion(cotizacion.getFecha_expiracion());
        }
        cotizacionLimpia.setSubtotal(validarMonto(cotizacion.getSubtotal(), "Subtotal"));
        if (cotizacion.getMonto_descuento() == null) {
            cotizacionLimpia.setMonto_descuento(BigDecimal.ZERO);
        } else {
            cotizacionLimpia.setMonto_descuento(validarMonto(cotizacion.getMonto_descuento(), "Monto de descuento"));
        }
        if (cotizacion.getTotal() == null) {
            cotizacionLimpia.setTotal(cotizacionLimpia.getSubtotal().subtract(cotizacionLimpia.getMonto_descuento()));
        } else {
            cotizacionLimpia.setTotal(validarMonto(cotizacion.getTotal(), "Total"));
        }
        if (cotizacion.getEstado() == null || cotizacion.getEstado().strip().isEmpty()) {
            cotizacionLimpia.setEstado("pendiente");
        } else {
            cotizacionLimpia.setEstado(cotizacion.getEstado().strip().toLowerCase());
        }
        return cotizacionLimpia;
    }
      
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private Integer validarEntero(Integer valor, String campo) {
        if (valor == null || valor <= 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
    private BigDecimal validarMonto(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
                return valor;
    }
}