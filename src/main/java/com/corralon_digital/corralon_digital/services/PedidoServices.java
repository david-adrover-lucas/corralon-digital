package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Pedido;
import com.corralon_digital.corralon_digital.repository.PedidoRepository;

@Service
public class PedidoServices {
    private PedidoRepository pedidoRepository;
    public PedidoServices(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }
// Métodos públicos
    // CRUD
    public void guardarPedido(Pedido pedido) {
        pedidoRepository.save(validarPedido(pedido));
    }
    public void editarPedido(Long id, Pedido pedido) {
        Pedido pedidoExistente = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con el ID: " + id));
        Pedido pedidoLimpio = validarPedido(pedido);
        pedidoExistente.setUsuarioComprador(pedidoLimpio.getUsuarioComprador());
        pedidoExistente.setEstado_general(pedidoLimpio.getEstado_general());
        pedidoExistente.setTotal_general(pedidoLimpio.getTotal_general());
        pedidoRepository.save(pedidoExistente);
    }
    public void eliminarPedido(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con el ID: " + id));
        pedidoRepository.delete(pedido);
    }
    public List<Pedido> listarPedidos() {
        return pedidoRepository.findAll();
    }
// Métodos personalizados
    public List<Pedido> listarEstadoGeneral(String estadoGeneral) {
        return pedidoRepository.findByEstadoGeneral(validarString(estadoGeneral, "Estado general"));
    }
    public List<Pedido> listarTotalGeneral(BigDecimal totalGeneral) {
        return pedidoRepository.findByTotalGeneral(validarDecimal(totalGeneral, "Total general"));
    }
    // Métodos privados
    private Pedido validarPedido(Pedido pedido) {
        if (pedido == null) {
            throw new RuntimeException("Pedido inexistente");
        }
        Pedido pedidoLimpio = new Pedido();
        if (pedido.getUsuarioComprador() == null) {
            throw new RuntimeException("Ingrese usuario comprador");
        }
        pedidoLimpio.setUsuarioComprador(pedido.getUsuarioComprador());
        if (pedido.getEstado_general() == null || pedido.getEstado_general().strip().isEmpty()) {
            pedidoLimpio.setEstado_general("pendiente");
        } else {
            pedidoLimpio.setEstado_general(pedido.getEstado_general().strip().toLowerCase());
        }
        if (pedido.getTotal_general() == null) {
            pedidoLimpio.setTotal_general(BigDecimal.ZERO);
        } else {
            pedidoLimpio.setTotal_general(validarDecimal(pedido.getTotal_general(), "Total general"));
        }
        return pedidoLimpio;
    }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private BigDecimal validarDecimal(BigDecimal valor, String campo) {
        if (valor == null || valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor;
    }
}
