package com.corralon_digital.corralon_digital.repository;


import com.corralon_digital.corralon_digital.models.OfertaProveedor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.query.Param;
import com.corralon_digital.corralon_digital.dto.panel.ProductoPublicadoResponse;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository 
public interface OfertaProveedorRepository extends JpaRepository<OfertaProveedor, Long> {
interface PublicacionProveedorProjection {
    Long getIdOferta();
    Long getIdProducto();
    String getNombre();
    String getMarca();
    String getUnidad();
    Boolean getActivo();
}

@Query("select o.idOferta as idOferta, p.idProducto as idProducto, p.nombre as nombre, "
        + "p.marca as marca, u.abreviatura as unidad, o.activo as activo "
        + "from OfertaProveedor o join o.producto p join p.unidad u "
        + "where o.empresaProveedor.idEmpresa = :empresaId")
List<PublicacionProveedorProjection> publicacionesParaResumen(@Param("empresaId") Long empresaId);

List<OfertaProveedor> findByPrecio (BigDecimal precio);
List<OfertaProveedor> findByStock (BigDecimal stock);
List<OfertaProveedor> findByStockActualizadoEn (LocalDateTime stockActualizadoEn);
List<OfertaProveedor> findByActivo (Boolean activo);
List<OfertaProveedor> findByPrecioBetween (BigDecimal desde, BigDecimal hasta);

boolean existsByEmpresaProveedorIdEmpresaAndProductoIdProducto(Long empresaId, Long productoId);

@Query(value = "select * from oferta_proveedor where id_oferta = :id for update", nativeQuery = true)
java.util.Optional<OfertaProveedor> findByIdForUpdate(@Param("id") Long id);

@Query("select new com.corralon_digital.corralon_digital.dto.panel.ProductoPublicadoResponse("
        + "o.idOferta, p.nombre, p.descripcion, p.marca, c.nombre, u.abreviatura, o.precio, o.stock, "
        + "usuario.nombreCompleto, e.razonSocial, o.stockActualizadoEn, o.activo) "
        + "from OfertaProveedor o join o.producto p join p.categoria c join p.unidad u "
        + "join o.empresaProveedor e join e.usuario usuario "
        + "where o.activo = true and e.estadoAprobacion = :aprobacion and usuario.estado = 'ACTIVO' "
        + "order by p.nombre, e.razonSocial")
List<ProductoPublicadoResponse> listarCatalogoActivo(@Param("aprobacion") EstadoAprobacion aprobacion);

@Query("select new com.corralon_digital.corralon_digital.dto.panel.ProductoPublicadoResponse("
        + "o.idOferta, p.nombre, p.descripcion, p.marca, c.nombre, u.abreviatura, o.precio, o.stock, "
        + "usuario.nombreCompleto, e.razonSocial, o.stockActualizadoEn, o.activo) "
        + "from OfertaProveedor o join o.producto p join p.categoria c join p.unidad u "
        + "join o.empresaProveedor e join e.usuario usuario "
        + "where e.idEmpresa = :empresaId order by o.stockActualizadoEn desc")
List<ProductoPublicadoResponse> listarPorEmpresa(@Param("empresaId") Long empresaId);

@Query("select o from OfertaProveedor o join fetch o.empresaProveedor e where o.idOferta = :id and e.idEmpresa = :empresaId")
java.util.Optional<OfertaProveedor> findByIdAndEmpresa(@Param("id") Long id, @Param("empresaId") Long empresaId);

}
