package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.Pedido;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByEstadoGeneral (String estadoGeneral);
    List<Pedido> findByTotalGeneral (BigDecimal totalGeneral);
}
