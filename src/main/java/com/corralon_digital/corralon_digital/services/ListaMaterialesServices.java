package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.ListaMateriales;
import com.corralon_digital.corralon_digital.repository.ListaMaterialesRepository;

@Service
public class ListaMaterialesServices {
    private ListaMaterialesRepository listaMaterialesRepository;
    public ListaMaterialesServices(ListaMaterialesRepository listaMaterialesRepository) {
        this.listaMaterialesRepository = listaMaterialesRepository;
    }
// Métodos públicos
    // CRUD
    public void guardarLista(ListaMateriales lista) {
        ListaMateriales listaLimpia = validarLista(lista);
        if (listaLimpia.getFechaCreacion() == null) {
            listaLimpia.setFechaCreacion(LocalDateTime.now());
        }
        listaMaterialesRepository.save(listaLimpia);
    }
    public void editarLista(Long id, ListaMateriales lista) {
        ListaMateriales listaExistente = listaMaterialesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lista de materiales no encontrada con el ID: " + id));
        ListaMateriales listaLimpia = validarLista(lista);
        listaExistente.setUsuarioComprador(listaLimpia.getUsuarioComprador());
        listaExistente.setNombre(listaLimpia.getNombre());
        listaExistente.setOrigen(listaLimpia.getOrigen());
        listaMaterialesRepository.save(listaExistente);
    }
    public void eliminarLista(Long id) {
        ListaMateriales lista = listaMaterialesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lista de materiales no encontrada con el ID: " + id));
        listaMaterialesRepository.delete(lista);
    }
    public List<ListaMateriales> listarListas() {
        return listaMaterialesRepository.findAll();
    }
    public List<ListaMateriales> listarFechaCreacion(LocalDateTime desde, LocalDateTime hasta) {
        validarRangoFechas(desde, hasta);
        return listaMaterialesRepository.findByFechaCreacionBetween(desde, hasta);
    }
    // Métodos privados
    private ListaMateriales validarLista(ListaMateriales lista) {
        if (lista == null) {
            throw new RuntimeException("Lista de materiales inexistente");
        }
        ListaMateriales listaLimpia = new ListaMateriales();
        if (lista.getUsuarioComprador() == null) {
            throw new RuntimeException("Ingrese usuario comprador");
        }
        listaLimpia.setUsuarioComprador(lista.getUsuarioComprador());
        listaLimpia.setNombre(validarString(lista.getNombre(), "Nombre"));
        listaLimpia.setOrigen(validarString(lista.getOrigen(), "Origen"));
        listaLimpia.setFechaCreacion(lista.getFechaCreacion());
        return listaLimpia;
    }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private void validarRangoFechas(LocalDateTime desde, LocalDateTime hasta) {
        if (desde == null || hasta == null) {
            throw new RuntimeException("Ingrese rango de fechas");
        }
        if (hasta.isBefore(desde)) {
            throw new RuntimeException("Rango de fechas inválido");
        }
    }
}
