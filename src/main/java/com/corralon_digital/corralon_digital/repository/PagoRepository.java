package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.Pago;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Repository 
public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByMonto(BigDecimal monto);
    List<Pago> findByComisionPlataforma(BigDecimal comisionPlataforma);
    List<Pago> findByEstado(String estado);
    List<Pago> findByMetodoPago(String metodoPago);
    List<Pago> findByFechaPagoBetween(LocalDateTime desde, LocalDateTime hasta);
}
