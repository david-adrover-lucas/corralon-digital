package com.corralon_digital.corralon_digital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corralon_digital.corralon_digital.models.ConversacionSoporte;

public interface ConversacionSoporteRepository extends JpaRepository<ConversacionSoporte, Long> {
    @EntityGraph(attributePaths = "usuario")
    List<ConversacionSoporte> findAllByOrderByFechaActualizacionDesc();

    @EntityGraph(attributePaths = "usuario")
    List<ConversacionSoporte> findByUsuarioIdUsuarioOrderByFechaActualizacionDesc(Long idUsuario);

    @EntityGraph(attributePaths = "usuario")
    Optional<ConversacionSoporte> findWithUsuarioByIdConversacion(Long idConversacion);
}
