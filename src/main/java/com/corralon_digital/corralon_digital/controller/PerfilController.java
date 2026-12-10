package com.corralon_digital.corralon_digital.controller;

import java.nio.file.Path;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaTypeFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.corralon_digital.corralon_digital.dto.perfil.PerfilEmpresaRequest;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilEmpresaResponse;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilPersonalRequest;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilPersonalResponse;
import com.corralon_digital.corralon_digital.services.PerfilService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/perfil")
public class PerfilController {
    private final PerfilService perfilService;
    private final SecurityContextRepository securityContextRepository;

    public PerfilController(PerfilService perfilService, SecurityContextRepository securityContextRepository) {
        this.perfilService = perfilService;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping
    public PerfilPersonalResponse obtener(Authentication authentication) {
        return perfilService.obtenerPerfilPersonal(authentication.getName());
    }

    @PutMapping
    public PerfilPersonalResponse actualizar(@RequestBody PerfilPersonalRequest request,
            Authentication authentication, HttpServletRequest servletRequest, HttpServletResponse servletResponse) {
        PerfilPersonalResponse perfil = perfilService.actualizarPerfilPersonal(authentication.getName(), request);
        Authentication actualizado = new UsernamePasswordAuthenticationToken(perfil.email(), null,
                authentication.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(actualizado);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);
        return perfil;
    }

    @GetMapping("/foto")
    public ResponseEntity<Resource> obtenerFoto(Authentication authentication) {
        Path archivo = perfilService.obtenerArchivoFoto(authentication.getName());
        MediaType tipo = MediaTypeFactory.getMediaType(archivo.getFileName().toString())
                .orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok().contentType(tipo).cacheControl(CacheControl.noCache())
                .body(new FileSystemResource(archivo));
    }

    @PostMapping(value = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public PerfilPersonalResponse actualizarFoto(@RequestParam("archivo") MultipartFile archivo,
            Authentication authentication) {
        return perfilService.guardarFoto(authentication.getName(), archivo);
    }

    @GetMapping("/empresa")
    public PerfilEmpresaResponse obtenerEmpresa(Authentication authentication) {
        return perfilService.obtenerPerfilEmpresa(authentication.getName());
    }

    @PostMapping("/empresa")
    public ResponseEntity<PerfilEmpresaResponse> asociarEmpresa(@RequestBody PerfilEmpresaRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(perfilService.asociarEmpresaComprador(authentication.getName(), request));
    }

    @PostMapping("/empresa/cambios")
    public ResponseEntity<PerfilEmpresaResponse> solicitarCambio(@RequestBody PerfilEmpresaRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(perfilService.solicitarCambioEmpresa(authentication.getName(), request));
    }
}
