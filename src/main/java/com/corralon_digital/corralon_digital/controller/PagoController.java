package com.corralon_digital.corralon_digital.controller;

import java.math.BigDecimal;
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

import com.corralon_digital.corralon_digital.models.Pago;
import com.corralon_digital.corralon_digital.services.PagoServices;

@RestController
@RequestMapping("/pagos")
public class PagoController {
    private final PagoServices pagoServices;

    public PagoController(PagoServices pagoServices) {
        this.pagoServices = pagoServices;
    }

    @PostMapping
    public void guardarPago(@RequestBody Pago pago) {
        pagoServices.guardarPago(pago);
    }

    @PutMapping("/{id}")
    public void editarPago(@PathVariable Long id, @RequestBody Pago pago) {
        pagoServices.editarPago(id, pago);
    }

    @DeleteMapping("/{id}")
    public void eliminarPago(@PathVariable Long id) {
        pagoServices.eliminarPago(id);
    }

    @GetMapping
    public List<Pago> listarPagos() {
        return pagoServices.listarPagos();
    }

    @GetMapping("/monto")
    public List<Pago> listarMonto(@RequestParam BigDecimal monto) {
        return pagoServices.listarMonto(monto);
    }

    @GetMapping("/comision")
    public List<Pago> listarComisionPlataforma(@RequestParam BigDecimal comisionPlataforma) {
        return pagoServices.listarComisionPlataforma(comisionPlataforma);
    }

    @GetMapping("/estado")
    public List<Pago> listarEstado(@RequestParam String estado) {
        return pagoServices.listarEstado(estado);
    }

    @GetMapping("/metodo")
    public List<Pago> listarMetodoPago(@RequestParam String metodoPago) {
        return pagoServices.listarMetodoPago(metodoPago);
    }

    @GetMapping("/fecha")
    public List<Pago> listarFechaPago(@RequestParam LocalDateTime desde, @RequestParam LocalDateTime hasta) {
        return pagoServices.listarFechaPago(desde, hasta);
    }
}
