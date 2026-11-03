package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.ItemOrden;
import com.corralon_digital.corralon_digital.repository.ItemOrdenRepository;

@Service
public class ItemCotizacionServices {
    private ItemOrdenRepository itemOrdenRepository;
    public void ItemOrdenServices(ItemOrdenRepository itemOrdenRepository) {
        this.itemOrdenRepository = itemOrdenRepository;
    }
  // Métodos públicos
    // CRUD
    public void guardarItemOrden(ItemOrden itemOrden) {
        itemOrdenRepository.save(validarItemOrden(itemOrden));
    }
    public void editarItemOrden(Long id, ItemOrden itemOrden) {
        ItemOrden itemExistente = itemOrdenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ítem de orden no encontrado con el ID: " + id));
        ItemOrden itemLimpio = validarItemOrden(itemOrden);
        itemExistente.setOrden(itemLimpio.getOrden());
        itemExistente.setProducto(itemLimpio.getProducto());
        itemExistente.setCantidad(itemLimpio.getCantidad());
        itemExistente.setPrecioUnitario(itemLimpio.getPrecioUnitario());
        itemExistente.setSubtotal(itemLimpio.getSubtotal());
        itemOrdenRepository.save(itemExistente);
    }
    public void eliminarItemOrden(Long id) {
        ItemOrden itemOrden = itemOrdenRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ítem de orden no encontrado con el ID: " + id));
        itemOrdenRepository.delete(itemOrden);
    }
    public List<ItemOrden> listarItemsOrden() {
        return itemOrdenRepository.findAll();
    }  
    // Métodos privados
    private ItemOrden validarItemOrden(ItemOrden itemOrden) {
        if (itemOrden == null) {
            throw new RuntimeException("Ítem de orden inexistente");
        }
        ItemOrden itemLimpio = new ItemOrden();
        if (itemOrden.getOrden() == null) {
            throw new RuntimeException("Ingrese orden");
        }
        itemLimpio.setOrden(itemOrden.getOrden());
        if (itemOrden.getProducto() == null) {
            throw new RuntimeException("Ingrese producto");
        }
        itemLimpio.setProducto(itemOrden.getProducto());
        itemLimpio.setCantidad(validarPositivo(itemOrden.getCantidad(), "Cantidad"));
        itemLimpio.setPrecioUnitario(validarMonto(itemOrden.getPrecioUnitario(), "Precio unitario"));
        if (itemOrden.getSubtotal() == null) {
            itemLimpio.setSubtotal(itemLimpio.getCantidad().multiply(itemLimpio.getPrecioUnitario()));
        } else {
            itemLimpio.setSubtotal(validarMonto(itemOrden.getSubtotal(), "Subtotal"));
        }
        return itemLimpio;
    }
    private BigDecimal validarPositivo(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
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
