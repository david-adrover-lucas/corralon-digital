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

import com.corralon_digital.corralon_digital.models.Envio;
import com.corralon_digital.corralon_digital.services.EnvioServices;

@RestController
@RequestMapping("/envios")
public class EnvioController {
    private final EnvioServices envioServices;

    public EnvioController(EnvioServices envioServices) {
        this.envioServices = envioServices;
    }

    @PostMapping
    public void guardarEnvio(@RequestBody Envio envio) {
        envioServices.guardarEnvio(envio);
    }

    @PutMapping("/{id}")
    public void editarEnvio(@PathVariable Long id, @RequestBody Envio envio) {
        envioServices.editarEnvio(id, envio);
    }

    @DeleteMapping("/{id}")
    public void eliminarEnvio(@PathVariable Long id) {
        envioServices.eliminarEnvio(id);
    }

    @GetMapping
    public List<Envio> listarEnvios() {
        return envioServices.listarEnvios();
    }
}
