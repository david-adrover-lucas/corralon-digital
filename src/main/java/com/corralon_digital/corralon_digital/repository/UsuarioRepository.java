package com.corralon_digital.corralon_digital.repository;

import com.corralon_digital.corralon_digital.models.Usuario;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository 
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
@Query("select count(u) from Usuario u where upper(u.rol.nombre) = 'ADMIN'")
long contarAdministradores();
@Query("select count(u) from Usuario u where upper(u.estado) = 'ACTIVO' and upper(u.rol.nombre) = upper(:rol)")
long contarActivosPorRol(@Param("rol") String rol);
@Query("select u from Usuario u join fetch u.rol where upper(u.rol.nombre) in ('COMPRADOR', 'PROVEEDOR') order by u.nombreCompleto")
List<Usuario> findAllCompradoresYProveedores();
@Query("select u from Usuario u join fetch u.rol where u.idUsuario = :id and upper(u.rol.nombre) in ('COMPRADOR', 'PROVEEDOR')")
Optional<Usuario> findCompradorOProveedorById(@Param("id") Long id);
boolean existsByEmailIgnoreCase(String email);
boolean existsByEmailIgnoreCaseAndIdUsuarioNot(String email, Long idUsuario);
@EntityGraph(attributePaths = "rol")
Optional<Usuario> findFirstByEmailIgnoreCase(String email);
boolean existsByDni(String dni);
boolean existsByDniAndIdUsuarioNot(String dni, Long idUsuario);
List <Usuario> findByNombreCompleto (String nombre);
List <Usuario> findByEmail (String email);
List <Usuario> findByTelefono (String telefono);
List <Usuario> findByDni (String dni);
List <Usuario> findByDireccion (String direccion);
List <Usuario> findByEstado (String estado);
List <Usuario> findByFechaRegistro (LocalDateTime fechaRegistro);
}
