package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.ItemOrden;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemOrdenRepository extends JpaRepository<ItemOrden, Long> {
    java.util.List<ItemOrden> findAllByOrdenIdOrden(Long idOrden);

}
