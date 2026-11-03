package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository 
public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    @Query("select e from Empresa e where e.razonSocial = ?1")
    List<Empresa> findByRazonSocial (String razonSocial);
    List<Empresa> findByCuit (String cuit);
    @Query("select e from Empresa e where e.condicionIva = ?1")
    List<Empresa> findByCondicionIva (CondicionIVA condicionIva);
    @Query("select e from Empresa e where e.tipoEmpresa = ?1")
    List<Empresa> findByTipoEmpresa (TipoEmpresa tipoEmpresa);
    @Query("select e from Empresa e where e.estadoAprobacion = ?1")
    List<Empresa> findByEstadoAprobacion (EstadoAprobacion estadoAprobacion);
}
