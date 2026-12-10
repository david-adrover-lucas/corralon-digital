package com.corralon_digital.corralon_digital.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.corralon_digital.corralon_digital.models.TramoPromocionOferta;

public interface TramoPromocionOfertaRepository extends JpaRepository<TramoPromocionOferta, Long> {
    List<TramoPromocionOferta> findAllByPromocionIdPromocionInOrderByIdTramo(List<Long> idsPromocion);
    List<TramoPromocionOferta> findAllByPromocionIdPromocionIn(List<Long> idsPromocion);
    List<TramoPromocionOferta> findAllByPromocionIdPromocionOrderByIdTramo(Long idPromocion);

    @Query(value = "select * from tramo_promocion_oferta where id_promocion = :idPromocion "
            + "order by id_tramo for update", nativeQuery = true)
    List<TramoPromocionOferta> findAllByPromocionIdForUpdate(@Param("idPromocion") Long idPromocion);
}
