package com.corralon_digital.corralon_digital.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.corralon_digital.corralon_digital.models.OrdenProveedor;
import java.util.List;
import java.math.BigDecimal;
import java.util.Optional;
import java.time.LocalDateTime;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



@Repository 
public interface OrdenProveedorRepository extends JpaRepository<OrdenProveedor, Long> {
    interface ResumenProveedorProjection {
        BigDecimal getVentasConfirmadas();
        Long getPedidosConfirmados();
        Long getPedidosPendientes();
    }

    interface VentaDiariaProveedorProjection {
        String getFecha();
        Long getPedidos();
        BigDecimal getMonto();
    }

    interface CompradorFrecuenteProjection {
        Long getIdUsuario();
        String getNombre();
        String getEmpresa();
        Long getPedidos();
        BigDecimal getMontoComprado();
    }

    @Query(value = "select coalesce(sum(case when upper(estado) in ('CONFIRMADO','EN_CAMINO','RETIRADO','ENTREGADO') "
            + "then total else 0 end), 0) as ventasConfirmadas, "
            + "sum(case when upper(estado) in ('CONFIRMADO','EN_CAMINO','RETIRADO','ENTREGADO') then 1 else 0 end) as pedidosConfirmados, "
            + "sum(case when upper(estado) = 'PENDIENTE' then 1 else 0 end) as pedidosPendientes "
            + "from orden_proveedor where id_empresa_proveedor = :idEmpresa "
            + "and fecha_creacion >= :desde and fecha_creacion < :hasta", nativeQuery = true)
    ResumenProveedorProjection resumenProveedor(@Param("idEmpresa") Long idEmpresa,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query(value = "select date_format(fecha_creacion, '%Y-%m-%d') as fecha, count(*) as pedidos, "
            + "coalesce(sum(total), 0) as monto from orden_proveedor "
            + "where id_empresa_proveedor = :idEmpresa and fecha_creacion >= :desde and fecha_creacion < :hasta "
            + "and upper(estado) in ('CONFIRMADO','EN_CAMINO','RETIRADO','ENTREGADO') "
            + "group by date(fecha_creacion) order by date(fecha_creacion)", nativeQuery = true)
    List<VentaDiariaProveedorProjection> ventasDiariasProveedor(@Param("idEmpresa") Long idEmpresa,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query(value = "select u.id_usuario as idUsuario, u.nombre_completo as nombre, "
            + "coalesce(e.razon_social, '') as empresa, count(op.id_orden) as pedidos, "
            + "coalesce(sum(op.total), 0) as montoComprado from orden_proveedor op "
            + "join pedido p on p.id_pedido = op.id_pedido "
            + "join usuario u on u.id_usuario = p.id_usuario_comprador "
            + "left join empresa e on e.id_usuario = u.id_usuario "
            + "where op.id_empresa_proveedor = :idEmpresa and op.fecha_creacion >= :desde and op.fecha_creacion < :hasta "
            + "and upper(op.estado) in ('CONFIRMADO','EN_CAMINO','RETIRADO','ENTREGADO') "
            + "group by u.id_usuario, u.nombre_completo, e.razon_social "
            + "order by count(op.id_orden) desc, sum(op.total) desc limit 5", nativeQuery = true)
    List<CompradorFrecuenteProjection> compradoresFrecuentes(@Param("idEmpresa") Long idEmpresa,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    interface ProductoVendidoProjection {
        Long getIdProducto();
        BigDecimal getUnidadesVendidas();
        Long getPedidos();
        BigDecimal getMontoVendido();
    }

    @Query(value = "select io.id_producto as idProducto, coalesce(sum(io.cantidad), 0) as unidadesVendidas, "
            + "count(distinct op.id_orden) as pedidos, coalesce(sum(io.subtotal), 0) as montoVendido "
            + "from orden_proveedor op join item_orden io on io.id_orden = op.id_orden "
            + "where op.id_empresa_proveedor = :idEmpresa and op.fecha_creacion >= :desde and op.fecha_creacion < :hasta "
            + "and upper(op.estado) in ('CONFIRMADO','EN_CAMINO','RETIRADO','ENTREGADO') and io.id_producto is not null "
            + "group by io.id_producto", nativeQuery = true)
    List<ProductoVendidoProjection> productosVendidosProveedor(@Param("idEmpresa") Long idEmpresa,
            @Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    interface VolumenDiarioProjection {
        String getFecha();
        Long getCantidadPedidos();
        BigDecimal getMontoPedidos();
    }

    @Query(value = "select date_format(fecha_creacion, '%Y-%m-%d') as fecha, count(*) as cantidadPedidos, "
            + "coalesce(sum(total), 0) as montoPedidos from orden_proveedor "
            + "where fecha_creacion >= :desde and fecha_creacion < :hasta "
            + "and upper(estado) not in ('CANCELADO', 'RECHAZADO') "
            + "group by date(fecha_creacion) order by date(fecha_creacion)", nativeQuery = true)
    List<VolumenDiarioProjection> volumenDiario(@Param("desde") java.time.LocalDateTime desde,
            @Param("hasta") java.time.LocalDateTime hasta);
    boolean existsByCotizacionIdCotizacion(Long idCotizacion);
    @Query(value = "select * from orden_proveedor where id_orden = :id for update", nativeQuery = true)
    Optional<OrdenProveedor> findByIdForUpdate(@Param("id") Long id);
    Optional<OrdenProveedor> findByIdOrdenAndEmpresaProveedorIdEmpresa(Long idOrden, Long idEmpresa);
    List<OrdenProveedor> findAllByEmpresaProveedorIdEmpresaOrderByIdOrdenDesc(Long idEmpresa);
    List<OrdenProveedor> findAllByPedidoUsuarioCompradorIdUsuarioOrderByIdOrdenDesc(Long idUsuario);
    List<OrdenProveedor> findByEstado(String estado);
    
    List<OrdenProveedor> findByTotal(BigDecimal total);
}
