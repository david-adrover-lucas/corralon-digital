package com.corralon_digital.corralon_digital.controller;

import java.math.BigDecimal;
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

import com.corralon_digital.corralon_digital.models.Pedido;
import com.corralon_digital.corralon_digital.services.PedidoServices;

@RestController
@RequestMapping("/pedidos")
public class PedidoController {
    private final PedidoServices pedidoServices;

    public PedidoController(PedidoServices pedidoServices) {
        this.pedidoServices = pedidoServices;
    }

    @PostMapping
    public void guardarPedido(@RequestBody Pedido pedido) {
        pedidoServices.guardarPedido(pedido);
    }

    @PutMapping("/{id}")
    public void editarPedido(@PathVariable Long id, @RequestBody Pedido pedido) {
        pedidoServices.editarPedido(id, pedido);
    }

    @DeleteMapping("/{id}")
    public void eliminarPedido(@PathVariable Long id) {
        pedidoServices.eliminarPedido(id);
    }

    @GetMapping
    public List<Pedido> listarPedidos() {
        return pedidoServices.listarPedidos();
    }

    @GetMapping("/estado")
    public List<Pedido> listarEstadoGeneral(@RequestParam String estadoGeneral) {
        return pedidoServices.listarEstadoGeneral(estadoGeneral);
    }

    @GetMapping("/total")
    public List<Pedido> listarTotalGeneral(@RequestParam BigDecimal totalGeneral) {
        return pedidoServices.listarTotalGeneral(totalGeneral);
    }
}
