package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class UsuarioServices {
    private UsuarioRepository usuarioRepository;
    public UsuarioServices(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
// Métodos públicos
// CRUD
    public void guardarUsuario(Usuario usuario) {
        Usuario usuarioLimpio = validarUsuario(usuario);
        if (usuarioLimpio.getFecha_registro() == null) {
            usuarioLimpio.setFecha_registro(LocalDateTime.now());
        }
        usuarioRepository.save(usuarioLimpio);
    }
    public void editarUsuario(Long id, Usuario usuario) {
        Usuario usuarioExistente = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el ID: " + id));
        Usuario usuarioLimpio = validarUsuario(usuario);
        usuarioExistente.setNombre_completo(usuarioLimpio.getNombre_completo());
        usuarioExistente.setEmail(usuarioLimpio.getEmail());
        usuarioExistente.setPassword_hash(usuarioLimpio.getPassword_hash());
        usuarioExistente.setDni(usuarioLimpio.getDni());
        usuarioExistente.setDireccion(usuarioLimpio.getDireccion());
        usuarioExistente.setTelefono(usuarioLimpio.getTelefono());
        usuarioExistente.setRol(usuarioLimpio.getRol());
        usuarioExistente.setEstado(usuarioLimpio.getEstado());
        usuarioRepository.save(usuarioExistente);
    }
    public void eliminarUsuario(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con el ID: " + id));
        usuarioRepository.delete(usuario);
    }
    public List<Usuario> listarUsuarios() {
        return usuarioRepository.findAll();
    }
        // Métodos personalizados
    public List<Usuario> listarNombreCompleto(String nombre) {
        return usuarioRepository.findByNombre_completo(validarString(nombre, "Nombre completo"));
    }
    public List<Usuario> listarEmail(String email) {
        return usuarioRepository.findByEmail(validarEmail(email));
    }
    public List<Usuario> listarTelefono(String telefono) {
        return usuarioRepository.findByTelefono(validarString(telefono, "Teléfono"));
    }
    public List<Usuario> listarDni(String dni) {
        return usuarioRepository.findByDni(validarDni(dni));
            }
    public List<Usuario> listarDireccion(String direccion) {
        return usuarioRepository.findByDireccion(validarString(direccion, "Dirección"));
    }
    public List<Usuario> listarEstado(String estado) {
        return usuarioRepository.findByEstado(validarString(estado, "Estado"));
    }
    public List<Usuario> listarFechaRegistro(LocalDateTime fechaRegistro) {
        if (fechaRegistro == null) {
            throw new RuntimeException("Ingrese fecha de registro");
        }
        return usuarioRepository.findByFecha_registro(fechaRegistro);
        }
// Métodos privados
    private Usuario validarUsuario(Usuario usuario) {
        if (usuario == null) {
            throw new RuntimeException("Usuario inexistente");
        }
        Usuario usuarioLimpio = new Usuario();
        usuarioLimpio.setNombre_completo(validarString(usuario.getNombre_completo(), "Nombre completo"));
        usuarioLimpio.setEmail(validarEmail(usuario.getEmail()));
        usuarioLimpio.setPassword_hash(validarString(usuario.getPassword_hash(), "Contraseña"));
        usuarioLimpio.setDni(validarDni(usuario.getDni()));
        usuarioLimpio.setDireccion(validarString(usuario.getDireccion(), "Dirección"));
        usuarioLimpio.setTelefono(validarString(usuario.getTelefono(), "Teléfono"));
    if (usuario.getRol() == null) {
            throw new RuntimeException("Ingrese rol");
        }
        usuarioLimpio.setRol(usuario.getRol());
        if (usuario.getEstado() == null || usuario.getEstado().strip().isEmpty()) {
            usuarioLimpio.setEstado("activo");
        } else {
            usuarioLimpio.setEstado(usuario.getEstado().strip().toLowerCase());
        }
        usuarioLimpio.setFecha_registro(usuario.getFecha_registro());
        return usuarioLimpio;
    }
    private String validarString(String valor, String campo) {
        if (valor == null || valor.strip().isEmpty()) {
            throw new RuntimeException("Ingrese " + campo);
        }
        return valor.strip();
    }
    private String validarEmail(String email) {
        String emailLimpio = validarString(email, "Email").toLowerCase();
        if (!emailLimpio.contains("@") || !emailLimpio.contains(".")) {
            throw new RuntimeException("Email erróneo");
        }
        return emailLimpio;
    }
    private String validarDni(String dni) {
        String dniLimpio = validarString(dni, "DNI").replace(".", "").replace(" ", "");
        if (dniLimpio.length() < 7 || dniLimpio.length() > 8) {
            throw new RuntimeException("DNI erróneo");
        }
        return dniLimpio;
    }
}
