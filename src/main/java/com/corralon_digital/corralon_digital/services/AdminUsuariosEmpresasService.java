package com.corralon_digital.corralon_digital.services;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.admin.UsuarioEmpresaDetalleResponse;
import com.corralon_digital.corralon_digital.dto.admin.UsuarioEmpresaResumenResponse;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class AdminUsuariosEmpresasService {
    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;

    public AdminUsuariosEmpresasService(UsuarioRepository usuarios, EmpresaRepository empresas) {
        this.usuarios = usuarios;
        this.empresas = empresas;
    }

    @Transactional(readOnly = true)
    public List<UsuarioEmpresaResumenResponse> listar(String rol, String estado, String asociacion, String busqueda) {
        String rolFiltro = normalizar(rol);
        String estadoFiltro = normalizar(estado);
        String asociacionFiltro = normalizar(asociacion);
        String termino = normalizar(busqueda);
        if (rolFiltro != null && !List.of("COMPRADOR", "PROVEEDOR").contains(rolFiltro)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El rol debe ser COMPRADOR o PROVEEDOR.");
        }
        if (asociacionFiltro != null && !List.of("CON_EMPRESA", "SIN_EMPRESA").contains(asociacionFiltro)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La asociación debe ser CON_EMPRESA o SIN_EMPRESA.");
        }

        Map<Long, Empresa> empresaPorUsuario = empresas.findAll().stream()
                .collect(Collectors.toMap(e -> e.getUsuario().getIdUsuario(), Function.identity()));

        return usuarios.findAllCompradoresYProveedores().stream()
                .filter(u -> rolFiltro == null || rolFiltro.equals(nombreRol(u)))
                .filter(u -> estadoFiltro == null || estadoFiltro.equalsIgnoreCase(u.getEstado()))
                .filter(u -> asociacionFiltro == null ||
                        (asociacionFiltro.equals("CON_EMPRESA") == empresaPorUsuario.containsKey(u.getIdUsuario())))
                .filter(u -> coincide(u, empresaPorUsuario.get(u.getIdUsuario()), termino))
                .map(u -> resumen(u, empresaPorUsuario.get(u.getIdUsuario())))
                .toList();
    }

    @Transactional(readOnly = true)
    public UsuarioEmpresaDetalleResponse detalle(Long id) {
        Usuario u = usuarios.findCompradorOProveedorById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró el comprador o proveedor."));
        Empresa e = empresas.findByUsuarioId(id).orElse(null);
        var usuario = new UsuarioEmpresaDetalleResponse.UsuarioPersonal(u.getIdUsuario(), u.getNombreCompleto(),
                u.getEmail(), u.getDni(), u.getTelefono(), u.getDireccion(), nombreRol(u), u.getEstado(), u.getFechaRegistro());
        var empresa = e == null ? null : new UsuarioEmpresaDetalleResponse.EmpresaComercial(e.getIdEmpresa(),
                e.getRazonSocial(), e.getCuit(), e.getTipoEmpresa() == null ? null : e.getTipoEmpresa().name(),
                e.getCondicionIva() == null ? null : e.getCondicionIva().name(), e.getEmailComercial(),
                e.getTelefonoComercial(), e.getDireccionFiscal(), e.getDireccionComercial(), e.getRepresentanteLegal(),
                e.getEstadoAprobacion() == null ? null : e.getEstadoAprobacion().name(), e.getFechaSolicitud(),
                e.getFechaAprobacion(), e.getMotivoRechazo());
        return new UsuarioEmpresaDetalleResponse(usuario, empresa);
    }

    private UsuarioEmpresaResumenResponse resumen(Usuario u, Empresa e) {
        return new UsuarioEmpresaResumenResponse(u.getIdUsuario(), u.getNombreCompleto(), u.getEmail(), nombreRol(u),
                u.getEstado(), u.getFechaRegistro(), e != null, e == null ? null : e.getRazonSocial(),
                e == null || e.getEstadoAprobacion() == null ? null : e.getEstadoAprobacion().name());
    }

    private boolean coincide(Usuario u, Empresa e, String termino) {
        if (termino == null) return true;
        String needle = termino.toLowerCase(Locale.ROOT);
        return contiene(u.getNombreCompleto(), needle) || contiene(u.getEmail(), needle) || contiene(u.getDni(), needle)
                || (e != null && (contiene(e.getRazonSocial(), needle) || contiene(e.getCuit(), needle)));
    }

    private boolean contiene(String valor, String needle) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(needle);
    }

    private String nombreRol(Usuario u) {
        return u.getRol() == null ? "" : u.getRol().getNombre().toUpperCase(Locale.ROOT);
    }

    private String normalizar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim().toUpperCase(Locale.ROOT);
    }
}
