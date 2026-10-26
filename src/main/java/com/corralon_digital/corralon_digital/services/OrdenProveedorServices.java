package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.OfertaProveedor;
import com.corralon_digital.corralon_digital.repository.OfertaProveedorRepository;

@Service
public class OrdenProveedorServices {
    private OfertaProveedorRepository ofertaProveedorRepository;
    public void OfertaProveedorServices(OfertaProveedorRepository ofertaProveedorRepository) {
        this.ofertaProveedorRepository = ofertaProveedorRepository;
    }
// Métodos públicos
    // CRUD
    public void guardarOferta(OfertaProveedor oferta) {
        OfertaProveedor ofertaLimpia = validarOferta(oferta);
        if (ofertaLimpia.getStock_actualizado_en() == null) {
            ofertaLimpia.setStock_actualizado_en(LocalDateTime.now());
        }
        ofertaProveedorRepository.save(ofertaLimpia);
    }
    public void editarOferta(Long id, OfertaProveedor oferta) {
        OfertaProveedor ofertaExistente = ofertaProveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oferta no encontrada con el ID: " + id));
        OfertaProveedor ofertaLimpia = validarOferta(oferta);
        ofertaExistente.setEmpresaProveedor(ofertaLimpia.getEmpresaProveedor());
        ofertaExistente.setProducto(ofertaLimpia.getProducto());
        ofertaExistente.setPrecio(ofertaLimpia.getPrecio());
        ofertaExistente.setStock(ofertaLimpia.getStock());
        ofertaExistente.setStock_actualizado_en(LocalDateTime.now());
        ofertaExistente.setActivo(ofertaLimpia.getActivo());
        ofertaProveedorRepository.save(ofertaExistente);
    }
public void eliminarOferta(Long id) {
        OfertaProveedor oferta = ofertaProveedorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Oferta no encontrada con el ID: " + id));
        ofertaProveedorRepository.delete(oferta);
    }
    public List<OfertaProveedor> listarOfertas() {
        return ofertaProveedorRepository.findAll();
    }
    // Métodos personalizados
    public List<OfertaProveedor> listarPrecio(BigDecimal precio) {
        return ofertaProveedorRepository.findByPrecio(validarMonto(precio, "Precio"));
    }
    public List<OfertaProveedor> listarStock(BigDecimal stock) {
        return ofertaProveedorRepository.findByStock(validarMonto(stock, "Stock"));
    }
    public List<OfertaProveedor> listarStockActualizadoEn(LocalDateTime stockActualizadoEn) {
        if (stockActualizadoEn == null) {
            throw new RuntimeException("Ingrese fecha de actualización de stock");
        }
        return ofertaProveedorRepository.findByStock_actualizado_en(stockActualizadoEn);
    }
    public List<OfertaProveedor> listarActivo(Boolean activo) {
        if (activo == null) {
            throw new RuntimeException("Ingrese estado activo");
        }
        return ofertaProveedorRepository.findByActivo(activo);
    }
    public List<OfertaProveedor> listarRangoPrecio(BigDecimal desde, BigDecimal hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de precios");
        }
        if (hasta.compareTo(desde) < 0) {
            throw new RuntimeException("Rango de precios inválido");
        }
        return ofertaProveedorRepository.findByRangoPrecio(desde, hasta);
    }
 // Métodos privados
    private OfertaProveedor validarOferta(OfertaProveedor oferta) {
        if (oferta == null) {
            throw new RuntimeException("Oferta inexistente");
        }
        OfertaProveedor ofertaLimpia = new OfertaProveedor();
        if (oferta.getEmpresaProveedor() == null) {
            throw new RuntimeException("Ingrese empresa proveedora");
        }
        ofertaLimpia.setEmpresaProveedor(oferta.getEmpresaProveedor());
        if (oferta.getProducto() == null) {
            throw new RuntimeException("Ingrese producto");
        }
        ofertaLimpia.setProducto(oferta.getProducto());
        ofertaLimpia.setPrecio(validarMonto(oferta.getPrecio(), "Precio"));
        ofertaLimpia.setStock(validarMonto(oferta.getStock(), "Stock"));
        ofertaLimpia.setStock_actualizado_en(oferta.getStock_actualizado_en());
        ofertaLimpia.setActivo(oferta.getActivo() == null ? Boolean.TRUE : oferta.getActivo());
        return ofertaLimpia;
    }
    private BigDecimal validarMonto(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
}
