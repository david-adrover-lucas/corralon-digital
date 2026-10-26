package com.corralon_digital.corralon_digital.services;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Rol;
import com.corralon_digital.corralon_digital.repository.RolRepository;

@Service
public class RolServices {
    private static final Set<String> ROLES_VALIDOS = Set.of("comprador", "proveedor", "admin");

    private final RolRepository rolRepository;

    public RolServices(RolRepository rolRepository) {
        this.rolRepository = rolRepository;
    }

    // Métodos públicos
    // CRUD
    public void guardarRol(Rol rol) { // rol que manda el usuario
        if (rol == null) {
            throw new IllegalArgumentException("El rol no puede ser nulo");
        }
        Rol rolLimpio = new Rol(); // rol vacío para recibir los datos limpios
        rolLimpio.setNombre(validarString(rol.getNombre()));
        rolRepository.save(rolLimpio);
    }

    public void editarRol(Long id, String nombre) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con el ID: " + id));
        rol.setNombre(validarString(nombre));
        rolRepository.save(rol);
    }

    public void eliminarRol(Long id) {
        Rol rol = rolRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rol no encontrado con el ID: " + id));
        rolRepository.delete(rol);
    }

    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    // Métodos personalizados
    public List<Rol> listarNombre(String nombre) {
        String nombreLimpio = validarString(nombre);
        return rolRepository.findByNombre(nombreLimpio);
    }

    // Métodos privados
    private String validarString(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("Rol vacío o inexistente");
        }
        String nombreLimpio = nombre.strip().toLowerCase();
        if (!ROLES_VALIDOS.contains(nombreLimpio)) {
            throw new IllegalArgumentException("Rol inexistente: " + nombreLimpio);
        }
        return nombreLimpio;
    }
}
