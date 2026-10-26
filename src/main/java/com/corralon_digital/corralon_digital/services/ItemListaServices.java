package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.ItemLista;
import com.corralon_digital.corralon_digital.repository.ItemListaRepository;

@Service
public class ItemListaServices {
    private ItemListaRepository itemListaRepository;
    public ItemListaServices(ItemListaRepository itemListaRepository) {
        this.itemListaRepository = itemListaRepository;
    }
// Métodos públicos
    // CRUD
    public void guardarItemLista(ItemLista itemLista) {
        itemListaRepository.save(validarItemLista(itemLista));
    }
    public void editarItemLista(Long id, ItemLista itemLista) {
        ItemLista itemExistente = itemListaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ítem de lista no encontrado con el ID: " + id));
        ItemLista itemLimpio = validarItemLista(itemLista);
        itemExistente.setLista(itemLimpio.getLista());
        itemExistente.setProducto(itemLimpio.getProducto());
        itemExistente.setCantidad(itemLimpio.getCantidad());
        itemExistente.setObservaciones(itemLimpio.getObservaciones());
        itemListaRepository.save(itemExistente);
    }
    public void eliminarItemLista(Long id) {
        ItemLista itemLista = itemListaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ítem de lista no encontrado con el ID: " + id));
        itemListaRepository.delete(itemLista);
    }
    public List<ItemLista> listarItemsLista() {
        return itemListaRepository.findAll();
    }
    public List<ItemLista> listarObservaciones(String observaciones) {
        return itemListaRepository.findByObservaciones(validarString(observaciones, "Observaciones"));
    }
    // Métodos privados
    private ItemLista validarItemLista(ItemLista itemLista) {
        if (itemLista == null) {
            throw new RuntimeException("Ítem de lista inexistente");
        }
        ItemLista itemLimpio = new ItemLista();
        if (itemLista.getLista() == null) {
            throw new RuntimeException("Ingrese lista de materiales");
        }
        itemLimpio.setLista(itemLista.getLista());
        if (itemLista.getProducto() == null) {
            throw new RuntimeException("Ingrese producto");
        }
        itemLimpio.setProducto(itemLista.getProducto());
        itemLimpio.setCantidad(validarDecimal(itemLista.getCantidad(), "Cantidad"));
        itemLimpio.setObservaciones(validarOpcional(itemLista.getObservaciones()));
        return itemLimpio;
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
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
}