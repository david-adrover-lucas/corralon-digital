package com.corralon_digital.corralon_digital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corralon_digital.corralon_digital.models.MensajeSoporte;

public interface MensajeSoporteRepository extends JpaRepository<MensajeSoporte, Long> {
    @EntityGraph(attributePaths = "autor")
    List<MensajeSoporte> findByConversacionIdConversacionOrderByFechaCreacionAsc(Long idConversacion);
}
