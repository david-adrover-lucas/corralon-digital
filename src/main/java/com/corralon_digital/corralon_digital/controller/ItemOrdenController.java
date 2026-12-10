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
import com.corralon_digital.corralon_digital.services.ItemOrdenServices;

@RestController
@RequestMapping("/items-orden")
public class ItemOrdenController {
    private final ItemOrdenServices itemOrdenServices;

    public ItemOrdenController(ItemOrdenServices itemOrdenServices) {
        this.itemOrdenServices = itemOrdenServices;
    }

    @PostMapping
    public void guardarItemOrden(@RequestBody ItemOrden itemOrden) {
        itemOrdenServices.guardarItemOrden(itemOrden);
    }

    @PutMapping("/{id}")
    public void editarItemOrden(@PathVariable Long id, @RequestBody ItemOrden itemOrden) {
        itemOrdenServices.editarItemOrden(id, itemOrden);
    }

    @DeleteMapping("/{id}")
    public void eliminarItemOrden(@PathVariable Long id) {
        itemOrdenServices.eliminarItemOrden(id);
    }

    @GetMapping
    public List<ItemOrden> listarItemsOrden() {
        return itemOrdenServices.listarItemsOrden();
    }
}
