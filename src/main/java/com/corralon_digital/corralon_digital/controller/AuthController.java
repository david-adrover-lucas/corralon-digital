package com.corralon_digital.corralon_digital.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Map;

import com.corralon_digital.corralon_digital.dto.auth.LoginRequest;
import com.corralon_digital.corralon_digital.dto.auth.AdminInicialRequest;
import com.corralon_digital.corralon_digital.dto.auth.RegistroRequest;
import com.corralon_digital.corralon_digital.dto.auth.RegistroResponse;
import com.corralon_digital.corralon_digital.dto.auth.SesionUsuarioResponse;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.services.RegistroService;
import com.corralon_digital.corralon_digital.services.AdminBootstrapService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final RegistroService registroService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final AdminBootstrapService adminBootstrapService;

    public AuthController(RegistroService registroService, AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository, UsuarioRepository usuarioRepository,
            EmpresaRepository empresaRepository, AdminBootstrapService adminBootstrapService) {
        this.registroService = registroService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.adminBootstrapService = adminBootstrapService;
    }

    @PostMapping("/registro")
    public ResponseEntity<RegistroResponse> registrar(@RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registroService.registrar(request));
    }

    @PostMapping("/admin-inicial")
    public ResponseEntity<RegistroResponse> crearAdministradorInicial(@RequestBody AdminInicialRequest request,
            @org.springframework.web.bind.annotation.RequestHeader(value = "X-Admin-Bootstrap-Token", required = false) String token) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminBootstrapService.crearAdministradorInicial(request, token));
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("token", token.getToken());
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request, HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        if (request.email() == null || request.password() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Correo o contraseña incorrectos, o cuenta pendiente de aprobación."));
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
            if (servletRequest.getSession(false) != null) {
                servletRequest.changeSessionId();
            }
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, servletRequest, servletResponse);
            return usuarioRepository.findFirstByEmailIgnoreCase(authentication.getName())
                    .<ResponseEntity<?>>map(usuario -> ResponseEntity.ok(respuestaSesion(usuario)))
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
        } catch (AuthenticationException exception) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Correo o contraseña incorrectos, o cuenta pendiente de aprobación."));
        }
    }

    @GetMapping("/session")
    public ResponseEntity<SesionUsuarioResponse> session(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return usuarioRepository.findFirstByEmailIgnoreCase(authentication.getName())
                .map(usuario -> ResponseEntity.ok(respuestaSesion(usuario)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }

    private String fotoUrl(String archivo) {
        return archivo == null || archivo.isBlank() ? null : "/perfil/foto?v=" + archivo;
    }

    private SesionUsuarioResponse respuestaSesion(Usuario usuario) {
        var empresa = empresaRepository.findByUsuarioId(usuario.getIdUsuario()).orElse(null);
        return new SesionUsuarioResponse(usuario.getIdUsuario(), usuario.getNombreCompleto(), usuario.getEmail(),
                usuario.getRol().getNombre(), usuario.getEstado(), fotoUrl(usuario.getFotoPerfil()),
                empresa == null || empresa.getEstadoAprobacion() == null ? null : empresa.getEstadoAprobacion().name(),
                empresa == null ? null : empresa.getMotivoRechazo());
    }
}
