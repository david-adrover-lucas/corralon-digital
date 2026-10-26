package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Plano;
import com.corralon_digital.corralon_digital.repository.PlanoRepository;

@Service
public class PlanoServices {
    private PlanoRepository planoRepository;
    public PlanoServices(PlanoRepository planoRepository) {
        this.planoRepository = planoRepository;
    }
    // Métodos públicos
    // CRUD
    public void guardarPlano(Plano plano) {
        planoRepository.save(validarPlano(plano));
    }
    public void editarPlano(Long id, Plano plano) {
        Plano planoExistente = planoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plano no encontrado con el ID: " + id));
        Plano planoLimpio = validarPlano(plano);
        planoExistente.setLista(planoLimpio.getLista());
        planoExistente.setUrl_archivo(planoLimpio.getUrl_archivo());
        planoExistente.setEstado_procesamiento(planoLimpio.getEstado_procesamiento());
        planoExistente.setResultado_json(planoLimpio.getResultado_json());
        planoExistente.setMensaje_error(planoLimpio.getMensaje_error());
        planoRepository.save(planoExistente);
    }
    public void eliminarPlano(Long id) {
        Plano plano = planoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Plano no encontrado con el ID: " + id));
        planoRepository.delete(plano);
    }
    public List<Plano> listarPlanos() {
        return planoRepository.findAll();
    }
    // Métodos personalizados

    public List<Plano> listarUrlArchivo(String urlArchivo) {
        return planoRepository.findByUrlArchivo(validarString(urlArchivo, "URL de archivo"));
    }
    public List<Plano> listarEstadoProcesamiento(String estadoProcesamiento) {
        return planoRepository.findByEstadoProcesamiento(validarString(estadoProcesamiento, "Estado de procesamiento"));
    }
    public List<Plano> listarResultadoJson(String resultadoJson) {
        return planoRepository.findByResultadoJson(validarString(resultadoJson, "Resultado JSON"));
    }
    public List<Plano> listarMensajeError(String mensajeError) {
        return planoRepository.findByMensajeError(validarString(mensajeError, "Mensaje de error"));
    }

     // Métodos privados
     
    private Plano validarPlano(Plano plano) {
        if (plano == null) {
            throw new RuntimeException("Plano inexistente");
        }
        Plano planoLimpio = new Plano();
        if (plano.getLista() == null) {
            throw new RuntimeException("Ingrese lista de materiales");
        }
        planoLimpio.setLista(plano.getLista());
        planoLimpio.setUrl_archivo(validarString(plano.getUrl_archivo(), "URL de archivo"));
        if (plano.getEstado_procesamiento() == null || plano.getEstado_procesamiento().strip().isEmpty()) {
            planoLimpio.setEstado_procesamiento("pendiente");
        } else {
            planoLimpio.setEstado_procesamiento(plano.getEstado_procesamiento().strip().toLowerCase());
        }
        planoLimpio.setResultado_json(validarOpcional(plano.getResultado_json()));
        planoLimpio.setMensaje_error(validarOpcional(plano.getMensaje_error()));
        return planoLimpio;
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

