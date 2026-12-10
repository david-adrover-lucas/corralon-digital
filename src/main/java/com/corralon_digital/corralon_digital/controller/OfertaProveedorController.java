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
import com.corralon_digital.corralon_digital.services.OfertaProveedorServices;

@RestController
@RequestMapping("/ofertas-proveedor")
public class OfertaProveedorController {
    private final OfertaProveedorServices ofertaProveedorServices;

    public OfertaProveedorController(OfertaProveedorServices ofertaProveedorServices) {
        this.ofertaProveedorServices = ofertaProveedorServices;
    }

    @PostMapping
    public void guardarOferta(@RequestBody OfertaProveedor oferta) {
        ofertaProveedorServices.guardarOferta(oferta);
    }

    @PutMapping("/{id}")
    public void editarOferta(@PathVariable Long id, @RequestBody OfertaProveedor oferta) {
        ofertaProveedorServices.editarOferta(id, oferta);
    }

    @DeleteMapping("/{id}")
    public void eliminarOferta(@PathVariable Long id) {
        ofertaProveedorServices.eliminarOferta(id);
    }

    @GetMapping
    public List<OfertaProveedor> listarOfertas() {
        return ofertaProveedorServices.listarOfertas();
    }

    @GetMapping("/precio")
    public List<OfertaProveedor> listarPrecio(@RequestParam BigDecimal precio) {
        return ofertaProveedorServices.listarPrecio(precio);
    }

    @GetMapping("/stock")
    public List<OfertaProveedor> listarStock(@RequestParam BigDecimal stock) {
        return ofertaProveedorServices.listarStock(stock);
    }

    @GetMapping("/stock-actualizado")
    public List<OfertaProveedor> listarStockActualizadoEn(@RequestParam LocalDateTime stockActualizadoEn) {
        return ofertaProveedorServices.listarStockActualizadoEn(stockActualizadoEn);
    }

    @GetMapping("/activo")
    public List<OfertaProveedor> listarActivo(@RequestParam Boolean activo) {
        return ofertaProveedorServices.listarActivo(activo);
    }

    @GetMapping("/rango-precio")
    public List<OfertaProveedor> listarRangoPrecio(@RequestParam BigDecimal desde, @RequestParam BigDecimal hasta) {
        return ofertaProveedorServices.listarRangoPrecio(desde, hasta);
    }
}
