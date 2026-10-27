package com.corralon_digital.corralon_digital.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.models.ItemLista;
import com.corralon_digital.corralon_digital.services.ItemListaServices;

@RestController
@RequestMapping("/items-lista")
public class ItemListaController {
    private final ItemListaServices itemListaServices;

    public ItemListaController(ItemListaServices itemListaServices) {
        this.itemListaServices = itemListaServices;
    }

    @PostMapping
    public void guardarItemLista(@RequestBody ItemLista itemLista) {
        itemListaServices.guardarItemLista(itemLista);
    }

    @PutMapping("/{id}")
    public void editarItemLista(@PathVariable Long id, @RequestBody ItemLista itemLista) {
        itemListaServices.editarItemLista(id, itemLista);
    }

    @DeleteMapping("/{id}")
    public void eliminarItemLista(@PathVariable Long id) {
        itemListaServices.eliminarItemLista(id);
    }

    @GetMapping
    public List<ItemLista> listarItemsLista() {
        return itemListaServices.listarItemsLista();
    }

    @GetMapping("/observaciones")
    public List<ItemLista> listarObservaciones(@RequestParam String observaciones) {
        return itemListaServices.listarObservaciones(observaciones);
    }
}
