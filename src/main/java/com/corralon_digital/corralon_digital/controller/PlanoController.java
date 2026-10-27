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

import com.corralon_digital.corralon_digital.models.Plano;
import com.corralon_digital.corralon_digital.services.PlanoServices;

@RestController
@RequestMapping("/planos")
public class PlanoController {
    private final PlanoServices planoServices;

    public PlanoController(PlanoServices planoServices) {
        this.planoServices = planoServices;
    }

    @PostMapping
    public void guardarPlano(@RequestBody Plano plano) {
        planoServices.guardarPlano(plano);
    }

    @PutMapping("/{id}")
    public void editarPlano(@PathVariable Long id, @RequestBody Plano plano) {
        planoServices.editarPlano(id, plano);
    }

    @DeleteMapping("/{id}")
    public void eliminarPlano(@PathVariable Long id) {
        planoServices.eliminarPlano(id);
    }

    @GetMapping
    public List<Plano> listarPlanos() {
        return planoServices.listarPlanos();
    }

    @GetMapping("/url")
    public List<Plano> listarUrlArchivo(@RequestParam String urlArchivo) {
        return planoServices.listarUrlArchivo(urlArchivo);
    }

    @GetMapping("/estado-procesamiento")
    public List<Plano> listarEstadoProcesamiento(@RequestParam String estadoProcesamiento) {
        return planoServices.listarEstadoProcesamiento(estadoProcesamiento);
    }

    @GetMapping("/resultado-json")
    public List<Plano> listarResultadoJson(@RequestParam String resultadoJson) {
        return planoServices.listarResultadoJson(resultadoJson);
    }

    @GetMapping("/mensaje-error")
    public List<Plano> listarMensajeError(@RequestParam String mensajeError) {
        return planoServices.listarMensajeError(mensajeError);
    }
}
