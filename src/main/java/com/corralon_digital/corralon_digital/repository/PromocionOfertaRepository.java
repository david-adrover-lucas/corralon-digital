package com.corralon_digital.corralon_digital.repository;

import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.corralon_digital.corralon_digital.models.PromocionOferta;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PromocionOfertaRepository extends JpaRepository<PromocionOferta, Long> {
    @EntityGraph(attributePaths = {"oferta", "oferta.producto", "oferta.producto.unidad"})
    List<PromocionOferta> findAllByOfertaEmpresaProveedorIdEmpresaOrderByFechaCreacionDesc(Long idEmpresa);

    @EntityGraph(attributePaths = {"oferta", "oferta.producto", "oferta.producto.unidad"})
    Optional<PromocionOferta> findByIdPromocionAndOfertaEmpresaProveedorIdEmpresa(Long idPromocion, Long idEmpresa);

    List<PromocionOferta> findAllByOfertaIdOferta(Long idOferta);

    @Query(value = "select * from promocion_oferta where id_oferta = :idOferta and activa = 1 "
            + "and fecha_inicio <= :ahora and (fecha_fin is null or fecha_fin > :ahora) for update",
            nativeQuery = true)
    List<PromocionOferta> findVigentesParaCompraForUpdate(@Param("idOferta") Long idOferta,
            @Param("ahora") LocalDateTime ahora);

    @Query("select p from PromocionOferta p where p.oferta.idOferta in :idsOfertas "
            + "and p.activa = true and p.fechaInicio <= :ahora "
            + "and (p.fechaFin is null or p.fechaFin > :ahora) and p.oferta.activo = true "
            + "order by p.fechaInicio desc")
    List<PromocionOferta> findVigentesParaCatalogo(@Param("idsOfertas") List<Long> idsOfertas,
            @Param("ahora") LocalDateTime ahora);
}
