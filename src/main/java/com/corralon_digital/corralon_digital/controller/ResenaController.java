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

import com.corralon_digital.corralon_digital.models.Resena;
import com.corralon_digital.corralon_digital.services.ResenaServices;

@RestController
@RequestMapping("/resenas")
public class ResenaController {
    private final ResenaServices resenaServices;

    public ResenaController(ResenaServices resenaServices) {
        this.resenaServices = resenaServices;
    }

    @PostMapping
    public void guardarResena(@RequestBody Resena resena) {
        resenaServices.guardarResena(resena);
    }

    @PutMapping("/{id}")
    public void editarResena(@PathVariable Long id, @RequestBody Resena resena) {
        resenaServices.editarResena(id, resena);
    }

    @DeleteMapping("/{id}")
    public void eliminarResena(@PathVariable Long id) {
        resenaServices.eliminarResena(id);
    }

    @GetMapping
    public List<Resena> listarResenas() {
        return resenaServices.listarResenas();
    }

    @GetMapping("/puntaje")
    public List<Resena> listarPuntaje(@RequestParam Integer puntaje) {
        return resenaServices.listarPuntaje(puntaje);
    }

    @GetMapping("/comentario")
    public List<Resena> listarComentario(@RequestParam String comentario) {
        return resenaServices.listarComentario(comentario);
    }

    @GetMapping("/fecha")
    public List<Resena> listarFecha(@RequestParam LocalDateTime fecha) {
        return resenaServices.listarFecha(fecha);
    }

    @GetMapping("/fecha-rango")
    public List<Resena> listarFechaRango(@RequestParam LocalDateTime desde, @RequestParam LocalDateTime hasta) {
        return resenaServices.listarFecha(desde, hasta);
    }
}
