package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.CotizacionProveedor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository 
public interface CotizacionProveedorRepository extends JpaRepository<CotizacionProveedor, Long> {
@Query(value = "select * from cotizacion_proveedor where id_cotizacion = :id for update", nativeQuery = true)
Optional<CotizacionProveedor> findByIdForUpdate(@Param("id") Long id);
boolean existsBySolicitudIdSolicitudAndEmpresaProveedorIdEmpresa(Long idSolicitud, Long idEmpresa);
boolean existsBySolicitudIdSolicitudAndEstado(Long idSolicitud, String estado);
List<CotizacionProveedor> findAllByEmpresaProveedorIdEmpresa(Long idEmpresa);
List<CotizacionProveedor> findAllBySolicitudIdSolicitudIn(List<Long> idsSolicitud);
java.util.Optional<CotizacionProveedor> findByIdCotizacionAndSolicitudUsuarioCompradorIdUsuario(Long id, Long idUsuario);
List<CotizacionProveedor> findByHorasValidez (Integer horasValidez);
List<CotizacionProveedor> findByFechaExpiracion (LocalDateTime fechaExpiracion);
List<CotizacionProveedor> findByFechaExpiracionBetween (LocalDateTime desde, LocalDateTime hasta);
List<CotizacionProveedor> findBySubtotal (BigDecimal subtotal);
List<CotizacionProveedor> findByMontoDescuento (BigDecimal montoDescuento);
List<CotizacionProveedor> findByTotal (BigDecimal total);
List<CotizacionProveedor> findByEstado (String estado);
}
