package com.corralon_digital.corralon_digital.services;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.soporte.CambiarEstadoSoporteRequest;
import com.corralon_digital.corralon_digital.dto.soporte.ConversacionSoporteResponse;
import com.corralon_digital.corralon_digital.dto.soporte.ConversacionSoporteResponse.MensajeResponse;
import com.corralon_digital.corralon_digital.dto.soporte.NuevaConversacionRequest;
import com.corralon_digital.corralon_digital.dto.soporte.NuevoMensajeRequest;
import com.corralon_digital.corralon_digital.models.ConversacionSoporte;
import com.corralon_digital.corralon_digital.models.MensajeSoporte;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.ConversacionSoporteRepository;
import com.corralon_digital.corralon_digital.repository.MensajeSoporteRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class SoporteService {
    private static final Set<String> CATEGORIAS = Set.of("BUG", "RECLAMO", "CONSULTA");
    private static final Set<String> ESTADOS = Set.of("NUEVO", "EN_ATENCION", "ESPERANDO_RESPUESTA", "RESUELTO");
    private final UsuarioRepository usuarios;
    private final ConversacionSoporteRepository conversaciones;
    private final MensajeSoporteRepository mensajes;

    public SoporteService(UsuarioRepository usuarios, ConversacionSoporteRepository conversaciones,
            MensajeSoporteRepository mensajes) {
        this.usuarios = usuarios;
        this.conversaciones = conversaciones;
        this.mensajes = mensajes;
    }

    @Transactional(readOnly = true)
    public List<ConversacionSoporteResponse> listar(Authentication auth) {
        Usuario actual = usuarioActual(auth);
        List<ConversacionSoporte> lista = esAdministrador(auth)
                ? conversaciones.findAllByOrderByFechaActualizacionDesc()
                : conversaciones.findByUsuarioIdUsuarioOrderByFechaActualizacionDesc(actual.getIdUsuario());
        return lista.stream().map(c -> respuesta(c, List.of())).toList();
    }

    @Transactional
    public ConversacionSoporteResponse crear(NuevaConversacionRequest request, Authentication auth) {
        Usuario actual = usuarioActual(auth);
        String categoria = limpiar(request.categoria()).toUpperCase(Locale.ROOT);
        if (!CATEGORIAS.contains(categoria)) throw error(HttpStatus.BAD_REQUEST, "Elegí una categoría válida.");
        String asunto = limpiar(request.asunto());
        validarTexto(asunto, 120, "El asunto debe tener entre 4 y 120 caracteres.");
        String texto = limpiar(request.mensaje());
        validarTexto(texto, 5000, "El mensaje debe tener entre 2 y 5000 caracteres.");

        ConversacionSoporte conversacion = new ConversacionSoporte();
        conversacion.setUsuario(actual);
        conversacion.setCategoria(categoria);
        conversacion.setEstado("NUEVO");
        conversacion.setAsunto(asunto);
        conversacion = conversaciones.save(conversacion);
        guardarMensaje(conversacion, actual, texto);
        return detalle(conversacion.getIdConversacion(), auth);
    }

    @Transactional(readOnly = true)
    public ConversacionSoporteResponse detalle(Long id, Authentication auth) {
        ConversacionSoporte conversacion = buscar(id);
        verificarAcceso(conversacion, auth);
        List<MensajeResponse> hilo = mensajes.findByConversacionIdConversacionOrderByFechaCreacionAsc(id)
                .stream().map(m -> new MensajeResponse(m.getIdMensaje(), m.getAutor().getIdUsuario(),
                        m.getAutor().getNombreCompleto(), esAdminUsuario(m.getAutor()), m.getMensaje(), m.getFechaCreacion()))
                .toList();
        return respuesta(conversacion, hilo);
    }

    @Transactional
    public ConversacionSoporteResponse agregarMensaje(Long id, NuevoMensajeRequest request, Authentication auth) {
        ConversacionSoporte conversacion = buscar(id);
        verificarAcceso(conversacion, auth);
        Usuario actual = usuarioActual(auth);
        String texto = limpiar(request.mensaje());
        validarTexto(texto, 5000, "El mensaje debe tener entre 2 y 5000 caracteres.");
        guardarMensaje(conversacion, actual, texto);
        conversacion.setEstado(esAdministrador(auth) ? "ESPERANDO_RESPUESTA" : "EN_ATENCION");
        conversaciones.save(conversacion);
        return detalle(id, auth);
    }

    @Transactional
    public ConversacionSoporteResponse cambiarEstado(Long id, CambiarEstadoSoporteRequest request, Authentication auth) {
        if (!esAdministrador(auth)) throw error(HttpStatus.FORBIDDEN, "Solo administración puede cambiar el estado.");
        ConversacionSoporte conversacion = buscar(id);
        String estado = limpiar(request.estado()).toUpperCase(Locale.ROOT);
        if (!ESTADOS.contains(estado)) throw error(HttpStatus.BAD_REQUEST, "Elegí un estado válido.");
        conversacion.setEstado(estado);
        conversaciones.save(conversacion);
        return detalle(id, auth);
    }

    private void guardarMensaje(ConversacionSoporte conversacion, Usuario autor, String texto) {
        MensajeSoporte mensaje = new MensajeSoporte();
        mensaje.setConversacion(conversacion);
        mensaje.setAutor(autor);
        mensaje.setMensaje(texto);
        mensajes.save(mensaje);
    }

    private ConversacionSoporte buscar(Long id) {
        return conversaciones.findWithUsuarioByIdConversacion(id)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la conversación."));
    }

    private void verificarAcceso(ConversacionSoporte conversacion, Authentication auth) {
        if (!esAdministrador(auth) && !conversacion.getUsuario().getIdUsuario().equals(usuarioActual(auth).getIdUsuario())) {
            throw error(HttpStatus.FORBIDDEN, "No tenés acceso a esta conversación.");
        }
    }

    private Usuario usuarioActual(Authentication auth) {
        if (auth == null) throw error(HttpStatus.UNAUTHORIZED, "Iniciá sesión para usar soporte.");
        return usuarios.findFirstByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró la cuenta de la sesión."));
    }

    private boolean esAdministrador(Authentication auth) {
        return auth != null && auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private boolean esAdminUsuario(Usuario usuario) {
        return usuario.getRol() != null && "ADMIN".equalsIgnoreCase(usuario.getRol().getNombre());
    }

    private ConversacionSoporteResponse respuesta(ConversacionSoporte c, List<MensajeResponse> hilo) {
        return new ConversacionSoporteResponse(c.getIdConversacion(), c.getUsuario().getIdUsuario(),
                c.getUsuario().getNombreCompleto(), c.getUsuario().getEmail(), c.getCategoria(), c.getEstado(),
                c.getAsunto(), c.getFechaCreacion(), c.getFechaActualizacion(), hilo);
    }

    private String limpiar(String value) { return value == null ? "" : value.trim(); }
    private void validarTexto(String value, int max, String mensaje) {
        if (value.length() < 2 || value.length() > max) throw error(HttpStatus.BAD_REQUEST, mensaje);
    }
    private ResponseStatusException error(HttpStatus status, String mensaje) { return new ResponseStatusException(status, mensaje); }
}
