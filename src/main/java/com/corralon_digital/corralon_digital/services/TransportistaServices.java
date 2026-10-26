package com.corralon_digital.corralon_digital.services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Transportista;
import com.corralon_digital.corralon_digital.repository.TransportistaRepository;

@Service
public class TransportistaServices {
    private TransportistaRepository transportistaRepository;
    public TransportistaServices(TransportistaRepository transportistaRepository) {
        this.transportistaRepository = transportistaRepository;
    }
// Métodos públicos
// CRUD
    public void guardarTransportista(Transportista transportista) {
        transportistaRepository.save(validarTransportista(transportista));
    }
    public void editarTransportista(Long id, Transportista transportista) {
        Transportista transportistaExistente = transportistaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transportista no encontrado con el ID: " + id));
        Transportista transportistaLimpio = validarTransportista(transportista);
        transportistaExistente.setEmpresaProveedor(transportistaLimpio.getEmpresaProveedor());
        transportistaExistente.setNombre(transportistaLimpio.getNombre());
        transportistaExistente.setTipo(transportistaLimpio.getTipo());
        transportistaExistente.setTelefono(transportistaLimpio.getTelefono());
        transportistaExistente.setCuit(transportistaLimpio.getCuit());
        transportistaRepository.save(transportistaExistente);
    }
    public void eliminarTransportista(Long id) {
        Transportista transportista = transportistaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transportista no encontrado con el ID: " + id));
        transportistaRepository.delete(transportista);
    }
    public List<Transportista> listarTransportistas() {
        return transportistaRepository.findAll();
    }
// Métodos personalizados
    public List<Transportista> listarNombre(String nombre) {
        return transportistaRepository.findByNombre(validarString(nombre, "Nombre"));
    }
    public List<Transportista> listarTipo(String tipo) {
        return transportistaRepository.findByTipo(validarString(tipo, "Tipo"));
    }
    public List<Transportista> listarCuit(String cuit) {
        return transportistaRepository.findByCuit(validarCuit(cuit));
    }
    public List<Transportista> listarTelefono(String telefono) {
        return transportistaRepository.findByTelefono(validarString(telefono, "Teléfono"));
    }
// Métodos privados
    private Transportista validarTransportista(Transportista transportista) {
        if (transportista == null) {
            throw new RuntimeException("Transportista inexistente");
        }
        Transportista transportistaLimpio = new Transportista();
        if (transportista.getEmpresaProveedor() == null) {
            throw new RuntimeException("Ingrese empresa proveedora");
        }
        transportistaLimpio.setEmpresaProveedor(transportista.getEmpresaProveedor());
        transportistaLimpio.setNombre(validarString(transportista.getNombre(), "Nombre"));
        transportistaLimpio.setTipo(validarString(transportista.getTipo(), "Tipo"));
        transportistaLimpio.setTelefono(validarString(transportista.getTelefono(), "Teléfono"));
        transportistaLimpio.setCuit(validarCuit(transportista.getCuit()));
        return transportistaLimpio;
        }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private String validarCuit(String cuit) {
        if (cuit == null || cuit.strip().isEmpty()) {
            throw new RuntimeException("CUIT erróneo");
        }
        String cuitLimpio = cuit.strip().replace("-", "");
        if (cuitLimpio.length() != 11) {
            throw new RuntimeException("CUIT erróneo");
        }
        return cuitLimpio;
        }
}
