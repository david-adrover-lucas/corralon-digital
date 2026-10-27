package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.models.ItemOrden;
import com.corralon_digital.corralon_digital.services.ItemCotizacionServices;

@RestController
@RequestMapping("/items-cotizacion")
public class ItemCotizacionController {
    private final ItemCotizacionServices itemCotizacionServices;

    public ItemCotizacionController(ItemCotizacionServices itemCotizacionServices) {
        this.itemCotizacionServices = itemCotizacionServices;
    }

    @PostMapping
    public void guardarItemOrden(@RequestBody ItemOrden itemOrden) {
        itemCotizacionServices.guardarItemOrden(itemOrden);
    }

    @PutMapping("/{id}")
    public void editarItemOrden(@PathVariable Long id, @RequestBody ItemOrden itemOrden) {
        itemCotizacionServices.editarItemOrden(id, itemOrden);
    }

    @DeleteMapping("/{id}")
    public void eliminarItemOrden(@PathVariable Long id) {
        itemCotizacionServices.eliminarItemOrden(id);
    }

    @GetMapping
    public List<ItemOrden> listarItemsOrden() {
        return itemCotizacionServices.listarItemsOrden();
    }
}
