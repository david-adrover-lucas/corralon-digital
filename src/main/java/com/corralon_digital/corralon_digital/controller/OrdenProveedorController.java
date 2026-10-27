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

import com.corralon_digital.corralon_digital.models.OfertaProveedor;
import com.corralon_digital.corralon_digital.services.OrdenProveedorServices;

@RestController
@RequestMapping("/ordenes-proveedor")
public class OrdenProveedorController {
    private final OrdenProveedorServices ordenProveedorServices;

    public OrdenProveedorController(OrdenProveedorServices ordenProveedorServices) {
        this.ordenProveedorServices = ordenProveedorServices;
    }

    @PostMapping
    public void guardarOferta(@RequestBody OfertaProveedor oferta) {
        ordenProveedorServices.guardarOferta(oferta);
    }

    @PutMapping("/{id}")
    public void editarOferta(@PathVariable Long id, @RequestBody OfertaProveedor oferta) {
        ordenProveedorServices.editarOferta(id, oferta);
    }

    @DeleteMapping("/{id}")
    public void eliminarOferta(@PathVariable Long id) {
        ordenProveedorServices.eliminarOferta(id);
    }

    @GetMapping
    public List<OfertaProveedor> listarOfertas() {
        return ordenProveedorServices.listarOfertas();
    }

    @GetMapping("/precio")
    public List<OfertaProveedor> listarPrecio(@RequestParam BigDecimal precio) {
        return ordenProveedorServices.listarPrecio(precio);
    }

    @GetMapping("/stock")
    public List<OfertaProveedor> listarStock(@RequestParam BigDecimal stock) {
        return ordenProveedorServices.listarStock(stock);
    }

    @GetMapping("/stock-actualizado")
    public List<OfertaProveedor> listarStockActualizadoEn(@RequestParam LocalDateTime stockActualizadoEn) {
        return ordenProveedorServices.listarStockActualizadoEn(stockActualizadoEn);
    }

    @GetMapping("/activo")
    public List<OfertaProveedor> listarActivo(@RequestParam Boolean activo) {
        return ordenProveedorServices.listarActivo(activo);
    }

    @GetMapping("/rango-precio")
    public List<OfertaProveedor> listarRangoPrecio(@RequestParam BigDecimal desde, @RequestParam BigDecimal hasta) {
        return ordenProveedorServices.listarRangoPrecio(desde, hasta);
    }
}
