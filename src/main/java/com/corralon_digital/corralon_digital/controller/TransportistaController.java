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

import com.corralon_digital.corralon_digital.models.Transportista;
import com.corralon_digital.corralon_digital.services.TransportistaServices;

@RestController
@RequestMapping("/transportistas")
public class TransportistaController {
    private final TransportistaServices transportistaServices;

    public TransportistaController(TransportistaServices transportistaServices) {
        this.transportistaServices = transportistaServices;
    }

    @PostMapping
    public void guardarTransportista(@RequestBody Transportista transportista) {
        transportistaServices.guardarTransportista(transportista);
    }

    @PutMapping("/{id}")
    public void editarTransportista(@PathVariable Long id, @RequestBody Transportista transportista) {
        transportistaServices.editarTransportista(id, transportista);
    }

    @DeleteMapping("/{id}")
    public void eliminarTransportista(@PathVariable Long id) {
        transportistaServices.eliminarTransportista(id);
    }

    @GetMapping
    public List<Transportista> listarTransportistas() {
        return transportistaServices.listarTransportistas();
    }

    @GetMapping("/nombre")
    public List<Transportista> listarNombre(@RequestParam String nombre) {
        return transportistaServices.listarNombre(nombre);
    }

    @GetMapping("/tipo")
    public List<Transportista> listarTipo(@RequestParam String tipo) {
        return transportistaServices.listarTipo(tipo);
    }

    @GetMapping("/cuit")
    public List<Transportista> listarCuit(@RequestParam String cuit) {
        return transportistaServices.listarCuit(cuit);
    }

    @GetMapping("/telefono")
    public List<Transportista> listarTelefono(@RequestParam String telefono) {
        return transportistaServices.listarTelefono(telefono);
    }
}
