package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Resena;
import com.corralon_digital.corralon_digital.repository.ResenaRepository;

@Service
public class ResenaServices {
    private ResenaRepository resenaRepository;
    public ResenaServices(ResenaRepository resenaRepository) {
        this.resenaRepository = resenaRepository;
    }
        // Métodos públicos
    // CRUD
    public void guardarResena(Resena resena) {
        Resena resenaLimpia = validarResena(resena);
        if (resenaLimpia.getFecha() == null) {
            resenaLimpia.setFecha(LocalDateTime.now());
        }
        resenaRepository.save(resenaLimpia);
    }
    public void editarResena(Long id, Resena resena) {
        Resena resenaExistente = resenaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reseña no encontrada con el ID: " + id));
        Resena resenaLimpia = validarResena(resena);
        resenaExistente.setUsuarioComprador(resenaLimpia.getUsuarioComprador());
        resenaExistente.setEmpresaProveedor(resenaLimpia.getEmpresaProveedor());
        resenaExistente.setOrden(resenaLimpia.getOrden());
        resenaExistente.setPuntaje(resenaLimpia.getPuntaje());
        resenaExistente.setComentario(resenaLimpia.getComentario());
        resenaRepository.save(resenaExistente);
    }
    public void eliminarResena(Long id) {
        Resena resena = resenaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Reseña no encontrada con el ID: " + id));
        resenaRepository.delete(resena);
    }
    public List<Resena> listarResenas() {
        return resenaRepository.findAll();
    }
      // Métodos personalizados
    public List<Resena> listarPuntaje(Integer puntaje) {
        return resenaRepository.findByPuntaje(validarPuntaje(puntaje));
    }
    public List<Resena> listarComentario(String comentario) {
        return resenaRepository.findByComentario(validarString(comentario, "Comentario"));
    }
    public List<Resena> listarFecha(LocalDateTime fecha) {
        if (fecha == null) {
            throw new RuntimeException("Ingrese fecha");
        }
        return resenaRepository.findByFecha(fecha);
    }
    public List<Resena> listarFecha(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
        return resenaRepository.findByFechaBetween(desde, hasta);
    }
// Métodos privados
    private Resena validarResena(Resena resena) {
        if (resena == null) {
            throw new RuntimeException("Reseña inexistente");
        }
        Resena resenaLimpia = new Resena();
        if (resena.getUsuarioComprador() == null) {
            throw new RuntimeException("Ingrese usuario comprador");
        }
        resenaLimpia.setUsuarioComprador(resena.getUsuarioComprador());
        if (resena.getEmpresaProveedor() == null) {
            throw new RuntimeException("Ingrese empresa proveedora");
        }
        resenaLimpia.setEmpresaProveedor(resena.getEmpresaProveedor());
        if (resena.getOrden() == null) {
            throw new RuntimeException("Ingrese orden");
        }
        resenaLimpia.setOrden(resena.getOrden());
        resenaLimpia.setPuntaje(validarPuntaje(resena.getPuntaje()));
        resenaLimpia.setComentario(validarOpcional(resena.getComentario()));
        resenaLimpia.setFecha(resena.getFecha());
        return resenaLimpia;
    }
    private Integer validarPuntaje(Integer puntaje) {
        if (puntaje == null || puntaje < 1 || puntaje > 5) {
            throw new RuntimeException("El puntaje debe estar entre 1 y 5");
        }
        return puntaje;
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
