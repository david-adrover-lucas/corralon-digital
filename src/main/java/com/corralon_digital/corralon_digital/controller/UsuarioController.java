package com.corralon_digital.corralon_digital.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.services.UsuarioServices;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {
    private final UsuarioServices usuarioServices;

    public UsuarioController(UsuarioServices usuarioServices) {
        this.usuarioServices = usuarioServices;
    }

    @PostMapping
    public void guardarUsuario(@RequestBody Usuario usuario) {
        usuarioServices.guardarUsuario(usuario);
    }

    @PutMapping("/{id}")
    public void editarUsuario(@PathVariable Long id, @RequestBody Usuario usuario) {
        usuarioServices.editarUsuario(id, usuario);
    }

    @DeleteMapping("/{id}")
    public void eliminarUsuario(@PathVariable Long id) {
        usuarioServices.eliminarUsuario(id);
    }

    @GetMapping
    public List<Usuario> listarUsuarios() {
        return usuarioServices.listarUsuarios();
    }

    @GetMapping("/nombre")
    public List<Usuario> listarNombreCompleto(@RequestParam String nombre) {
        return usuarioServices.listarNombreCompleto(nombre);
    }

    @GetMapping("/email")
    public List<Usuario> listarEmail(@RequestParam String email) {
        return usuarioServices.listarEmail(email);
    }

    @GetMapping("/telefono")
    public List<Usuario> listarTelefono(@RequestParam String telefono) {
        return usuarioServices.listarTelefono(telefono);
    }

    @GetMapping("/dni")
    public List<Usuario> listarDni(@RequestParam String dni) {
        return usuarioServices.listarDni(dni);
    }

    @GetMapping("/direccion")
    public List<Usuario> listarDireccion(@RequestParam String direccion) {
        return usuarioServices.listarDireccion(direccion);
    }

    @GetMapping("/estado")
    public List<Usuario> listarEstado(@RequestParam String estado) {
        return usuarioServices.listarEstado(estado);
    }

    @GetMapping("/fecha-registro")
    public List<Usuario> listarFechaRegistro(@RequestParam LocalDateTime fechaRegistro) {
        return usuarioServices.listarFechaRegistro(fechaRegistro);
    }
}
