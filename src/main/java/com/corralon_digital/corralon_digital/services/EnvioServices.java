package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Envio;
import com.corralon_digital.corralon_digital.repository.EnvioRepository;

@Service
public class EnvioServices {
    private EnvioRepository envioRepository;
    public EnvioServices(EnvioRepository envioRepository) {
        this.envioRepository = envioRepository;
    }
       // Métodos públicos
    // CRUD
    public void guardarEnvio(Envio envio) {
        envioRepository.save(validarEnvio(envio));
    }
    public void editarEnvio(Long id, Envio envio) {
        Envio envioExistente = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con el ID: " + id));
                Envio envioLimpio = validarEnvio(envio);
        envioExistente.setOrden(envioLimpio.getOrden());
        envioExistente.setTransportista(envioLimpio.getTransportista());
        envioExistente.setFecha_despacho(envioLimpio.getFecha_despacho());
        envioExistente.setFecha_entrega_estimada(envioLimpio.getFecha_entrega_estimada());
        envioExistente.setFecha_entrega_real(envioLimpio.getFecha_entrega_real());
        envioRepository.save(envioExistente);
    }
    public void eliminarEnvio(Long id) {
        Envio envio = envioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Envío no encontrado con el ID: " + id));
        envioRepository.delete(envio);
    }
    public List<Envio> listarEnvios() {
        return envioRepository.findAll();
    }
 // Métodos privados
    private Envio validarEnvio(Envio envio) {
        if (envio == null) {
            throw new RuntimeException("Envío inexistente");
        }
        Envio envioLimpio = new Envio();
        if (envio.getOrden() == null) {
            throw new RuntimeException("Ingrese orden");
        }
        envioLimpio.setOrden(envio.getOrden());
        if (envio.getTransportista() == null) {
            throw new RuntimeException("Ingrese transportista");
        }
        envioLimpio.setTransportista(envio.getTransportista());
        envioLimpio.setFecha_despacho(envio.getFecha_despacho());
        envioLimpio.setFecha_entrega_estimada(envio.getFecha_entrega_estimada());
        envioLimpio.setFecha_entrega_real(envio.getFecha_entrega_real());
        if (envioLimpio.getFecha_despacho() != null && envioLimpio.getFecha_entrega_estimada() != null
                && envioLimpio.getFecha_entrega_estimada().isBefore(envioLimpio.getFecha_despacho())) {
            throw new RuntimeException("La fecha de entrega estimada no puede ser anterior al despacho");
        }
        return envioLimpio;
        }

}
