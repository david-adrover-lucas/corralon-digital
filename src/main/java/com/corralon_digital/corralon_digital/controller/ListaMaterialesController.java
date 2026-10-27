package com.corralon_digital.corralon_digital.controller;

import java.time.LocalDateTime;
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

import com.corralon_digital.corralon_digital.models.ListaMateriales;
import com.corralon_digital.corralon_digital.services.ListaMaterialesServices;

@RestController
@RequestMapping("/listas-materiales")
public class ListaMaterialesController {
    private final ListaMaterialesServices listaMaterialesServices;

    public ListaMaterialesController(ListaMaterialesServices listaMaterialesServices) {
        this.listaMaterialesServices = listaMaterialesServices;
    }

    @PostMapping
    public void guardarLista(@RequestBody ListaMateriales lista) {
        listaMaterialesServices.guardarLista(lista);
    }

    @PutMapping("/{id}")
    public void editarLista(@PathVariable Long id, @RequestBody ListaMateriales lista) {
        listaMaterialesServices.editarLista(id, lista);
    }

    @DeleteMapping("/{id}")
    public void eliminarLista(@PathVariable Long id) {
        listaMaterialesServices.eliminarLista(id);
    }

    @GetMapping
    public List<ListaMateriales> listarListas() {
        return listaMaterialesServices.listarListas();
    }

    @GetMapping("/fecha-creacion")
    public List<ListaMateriales> listarFechaCreacion(@RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta) {
        return listaMaterialesServices.listarFechaCreacion(desde, hasta);
    }
}
