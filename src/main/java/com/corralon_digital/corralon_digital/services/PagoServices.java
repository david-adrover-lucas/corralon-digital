package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Pago;
import com.corralon_digital.corralon_digital.repository.PagoRepository;

@Service
public class PagoServices {
    private PagoRepository pagoRepository;
    public PagoServices(PagoRepository pagoRepository) {
        this.pagoRepository = pagoRepository;
    }
// Métodos públicos
// CRUD
    public void guardarPago(Pago pago) {
        Pago pagoLimpio = validarPago(pago);
        if (pagoLimpio.getFecha_pago() == null) {
            pagoLimpio.setFecha_pago(LocalDateTime.now());
        }
        pagoRepository.save(pagoLimpio);
    }
    public void editarPago(Long id, Pago pago) {
        Pago pagoExistente = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con el ID: " + id));
        Pago pagoLimpio = validarPago(pago);
        pagoExistente.setOrden(pagoLimpio.getOrden());
        pagoExistente.setMonto(pagoLimpio.getMonto());
        pagoExistente.setComision_plataforma(pagoLimpio.getComision_plataforma());
        pagoExistente.setEstado(pagoLimpio.getEstado());
        pagoExistente.setMetodo_pago(pagoLimpio.getMetodo_pago());
        pagoRepository.save(pagoExistente);
    }

    public void eliminarPago(Long id) {
        Pago pago = pagoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pago no encontrado con el ID: " + id));
        pagoRepository.delete(pago);
    }
    public List<Pago> listarPagos() {
        return pagoRepository.findAll();
    }
    // Métodos personalizados
    public List<Pago> listarMonto(BigDecimal monto) {
        return pagoRepository.findByMonto(validarMonto(monto, "Monto"));
    }
    public List<Pago> listarComisionPlataforma(BigDecimal comisionPlataforma) {
        return pagoRepository.findByComision_plataforma(validarMonto(comisionPlataforma, "Comisión de plataforma"));
    }
    public List<Pago> listarEstado(String estado) {
        return pagoRepository.findByEstado(validarString(estado, "Estado"));
    }
    public List<Pago> listarMetodoPago(String metodoPago) {
        return pagoRepository.findByMetodPagos(validarString(metodoPago, "Método de pago"));
    }
    public List<Pago> listarFechaPago(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
        return pagoRepository.findByFecha_pago(desde, hasta);
    }
    // Métodos privados
    private Pago validarPago(Pago pago) {
        if (pago == null) {
            throw new RuntimeException("Pago inexistente");
        }
        Pago pagoLimpio = new Pago();
        if (pago.getOrden() == null) {
            throw new RuntimeException("Ingrese orden");
        }
        pagoLimpio.setOrden(pago.getOrden());
        pagoLimpio.setMonto(validarMonto(pago.getMonto(), "Monto"));
        if (pago.getComision_plataforma() == null) {
            pagoLimpio.setComision_plataforma(BigDecimal.ZERO);
        } else {
            pagoLimpio.setComision_plataforma(validarMonto(pago.getComision_plataforma(), "Comisión de plataforma"));
        }
        if (pago.getEstado() == null || pago.getEstado().strip().isEmpty()) {
            pagoLimpio.setEstado("pendiente");
        } else {
            pagoLimpio.setEstado(pago.getEstado().strip().toLowerCase());
        }
        pagoLimpio.setFecha_pago(pago.getFecha_pago());
        pagoLimpio.setMetodo_pago(validarString(pago.getMetodo_pago(), "Método de pago"));
        return pagoLimpio;
    }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private BigDecimal validarMonto(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
}
