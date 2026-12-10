package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.SolicitudCotizacion;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository 
public interface SolicitudCotizacionRepository extends JpaRepository<SolicitudCotizacion, Long> {
@Query(value = "select * from solicitud_cotizacion where id_solicitud = :id for update", nativeQuery = true)
java.util.Optional<SolicitudCotizacion> findByIdForUpdate(@Param("id") Long id);
boolean existsByListaIdLista(Long idLista);
java.util.Optional<SolicitudCotizacion> findFirstByListaIdListaOrderByFechaSolicitudDesc(Long idLista);
@EntityGraph(attributePaths = {"lista", "usuarioComprador"})
List<SolicitudCotizacion> findAllByUsuarioCompradorIdUsuarioOrderByFechaSolicitudDesc(Long idUsuario);
@EntityGraph(attributePaths = {"lista", "usuarioComprador"})
List<SolicitudCotizacion> findAllByOrderByFechaSolicitudDesc();
java.util.Optional<SolicitudCotizacion> findByIdSolicitudAndUsuarioCompradorIdUsuario(Long idSolicitud, Long idUsuario);
List<SolicitudCotizacion> findByFechaSolicitud (LocalDateTime fechaSolicitud);
List<SolicitudCotizacion> findByFechaSolicitudBetween (LocalDateTime desde, LocalDateTime hasta);

}
