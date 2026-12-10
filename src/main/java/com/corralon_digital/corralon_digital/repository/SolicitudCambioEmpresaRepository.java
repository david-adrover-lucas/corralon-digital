package com.corralon_digital.corralon_digital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.SolicitudCambioEmpresa;

public interface SolicitudCambioEmpresaRepository extends JpaRepository<SolicitudCambioEmpresa, Long> {
    long countByEstado(EstadoAprobacion estado);
    boolean existsByEmpresaIdEmpresaAndEstado(Long idEmpresa, EstadoAprobacion estado);

    Optional<SolicitudCambioEmpresa> findFirstByEmpresaIdEmpresaOrderByFechaSolicitudDesc(Long idEmpresa);

    @EntityGraph(attributePaths = {"empresa", "solicitante"})
    List<SolicitudCambioEmpresa> findAllByEstadoOrderByFechaSolicitudAsc(EstadoAprobacion estado);

    @EntityGraph(attributePaths = {"empresa", "solicitante", "administradorResolutor"})
    Optional<SolicitudCambioEmpresa> findById(Long id);

    @Query(value = "select * from solicitud_cambio_empresa where id_solicitud_cambio = :id for update", nativeQuery = true)
    Optional<SolicitudCambioEmpresa> findByIdForUpdate(@Param("id") Long id);
}
