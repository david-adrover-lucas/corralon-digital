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

import com.corralon_digital.corralon_digital.models.Beneficio;
import com.corralon_digital.corralon_digital.services.BeneficioServices;

@RestController
@RequestMapping("/beneficios")
public class BeneficioController {
    private final BeneficioServices beneficioServices;

    public BeneficioController(BeneficioServices beneficioServices) {
        this.beneficioServices = beneficioServices;
    }

    @PostMapping
    public void guardarBeneficio(@RequestBody Beneficio beneficio) {
        beneficioServices.guardarBeneficio(beneficio);
    }

    @PutMapping("/{id}")
    public void editarBeneficio(@PathVariable Long id, @RequestBody Beneficio beneficio) {
        beneficioServices.editarBeneficio(id, beneficio);
    }

    @DeleteMapping("/{id}")
    public void eliminarBeneficio(@PathVariable Long id) {
        beneficioServices.eliminarBeneficio(id);
    }

    @GetMapping
    public List<Beneficio> listarBeneficios() {
        return beneficioServices.listarBeneficios();
    }
}
