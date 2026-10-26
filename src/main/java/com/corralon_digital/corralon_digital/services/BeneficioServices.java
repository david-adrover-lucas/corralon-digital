package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Beneficio;
import com.corralon_digital.corralon_digital.repository.BeneficioRepository;

@Service
public class BeneficioServices {
    private BeneficioRepository beneficioRepository;
    public BeneficioServices(BeneficioRepository beneficioRepository) {
        this.beneficioRepository = beneficioRepository;
    }
// Métodos públicos
// CRUD
    public void guardarBeneficio(Beneficio beneficio) {
        beneficioRepository.save(validarBeneficio(beneficio));
    }
    public void editarBeneficio(Long id, Beneficio beneficio) {
        Beneficio beneficioExistente = beneficioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficio no encontrado con el ID: " + id));
        Beneficio beneficioLimpio = validarBeneficio(beneficio);
        beneficioExistente.setEmpresa(beneficioLimpio.getEmpresa());
        beneficioExistente.setTipo(beneficioLimpio.getTipo());
        beneficioExistente.setDescripcion(beneficioLimpio.getDescripcion());
        beneficioExistente.setValor(beneficioLimpio.getValor());
        beneficioExistente.setEs_porcentaje(beneficioLimpio.getEs_porcentaje());
        beneficioExistente.setCondicion_monto_minimo(beneficioLimpio.getCondicion_monto_minimo());
        beneficioRepository.save(beneficioExistente);
    }
    public void eliminarBeneficio(Long id) {
        Beneficio beneficio = beneficioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Beneficio no encontrado con el ID: " + id));
        beneficioRepository.delete(beneficio);
    }
    public List<Beneficio> listarBeneficios() {
        return beneficioRepository.findAll();
    }
    
//Médotos privados

private Beneficio validarBeneficio(Beneficio beneficio) {
        if (beneficio == null) {
            throw new RuntimeException("Beneficio inexistente");
        }
        Beneficio beneficioLimpio = new Beneficio();
        if (beneficio.getEmpresa() == null) {
            throw new RuntimeException("Ingrese empresa");
        }
        beneficioLimpio.setEmpresa(beneficio.getEmpresa());
        beneficioLimpio.setTipo(validarString(beneficio.getTipo(), "Tipo"));
        beneficioLimpio.setDescripcion(validarOpcional(beneficio.getDescripcion()));
        beneficioLimpio.setValor(validarDecimal(beneficio.getValor(), "Valor"));
        beneficioLimpio.setEs_porcentaje(beneficio.getEs_porcentaje() == null ? Boolean.FALSE : beneficio.getEs_porcentaje());
        if (beneficio.getCondicion_monto_minimo() == null) {
            beneficioLimpio.setCondicion_monto_minimo(BigDecimal.ZERO);
        } else if (beneficio.getCondicion_monto_minimo().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Monto mínimo inválido");
        } else {
            beneficioLimpio.setCondicion_monto_minimo(beneficio.getCondicion_monto_minimo());
        }
        return beneficioLimpio;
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
    private BigDecimal validarDecimal(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
}
    