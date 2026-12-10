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

import com.corralon_digital.corralon_digital.models.CotizacionProveedor;
import com.corralon_digital.corralon_digital.services.CotizacionProveedorServices;

@RestController
@RequestMapping("/cotizaciones-proveedor")
public class CotizacionProveedorController {
    private final CotizacionProveedorServices cotizacionProveedorServices;

    public CotizacionProveedorController(CotizacionProveedorServices cotizacionProveedorServices) {
        this.cotizacionProveedorServices = cotizacionProveedorServices;
    }

    @PostMapping
    public void guardarCotizacion(@RequestBody CotizacionProveedor cotizacion) {
        cotizacionProveedorServices.guardarCotizacion(cotizacion);
    }

    @PutMapping("/{id}")
    public void editarCotizacion(@PathVariable Long id, @RequestBody CotizacionProveedor cotizacion) {
        cotizacionProveedorServices.editarCotizacion(id, cotizacion);
    }

    @DeleteMapping("/{id}")
    public void eliminarCotizacion(@PathVariable Long id) {
        cotizacionProveedorServices.eliminarCotizacion(id);
    }

    @GetMapping
    public List<CotizacionProveedor> listarCotizaciones() {
        return cotizacionProveedorServices.listarCotizaciones();
    }

    @GetMapping("/horas-validez")
    public List<CotizacionProveedor> listarHorasValidez(@RequestParam Integer horasValidez) {
        return cotizacionProveedorServices.listarHorasValidez(horasValidez);
    }

    @GetMapping("/fecha-expiracion")
    public List<CotizacionProveedor> listarFechaExpiracion(@RequestParam LocalDateTime fechaExpiracion) {
        return cotizacionProveedorServices.listarFechaExpiracion(fechaExpiracion);
    }

    @GetMapping("/fecha-expiracion-rango")
    public List<CotizacionProveedor> listarFechaExpiracionRango(@RequestParam LocalDateTime desde,
            @RequestParam LocalDateTime hasta) {
        return cotizacionProveedorServices.listarFechaExpiracion(desde, hasta);
    }

    @GetMapping("/subtotal")
    public List<CotizacionProveedor> listarSubtotal(@RequestParam BigDecimal subtotal) {
        return cotizacionProveedorServices.listarSubtotal(subtotal);
    }

    @GetMapping("/descuento")
    public List<CotizacionProveedor> listarMontoDescuento(@RequestParam BigDecimal montoDescuento) {
        return cotizacionProveedorServices.listarMontoDescuento(montoDescuento);
    }

    @GetMapping("/total")
    public List<CotizacionProveedor> listarTotal(@RequestParam BigDecimal total) {
        return cotizacionProveedorServices.listarTotal(total);
    }

    @GetMapping("/estado")
    public List<CotizacionProveedor> listarEstado(@RequestParam String estado) {
        return cotizacionProveedorServices.listarEstado(estado);
    }
}
