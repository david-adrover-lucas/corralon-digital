package com.corralon_digital.corralon_digital.services;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.perfil.EmpresaPendienteResponse;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class AprobacionEmpresaService {
    private final EmpresaRepository empresas;
    private final UsuarioRepository usuarios;

    public AprobacionEmpresaService(EmpresaRepository empresas, UsuarioRepository usuarios) {
        this.empresas = empresas;
        this.usuarios = usuarios;
    }

    @Transactional(readOnly = true)
    public List<EmpresaPendienteResponse> listarPendientes() {
        return empresas.findAllByEstadoAprobacionOrderByFechaSolicitudAsc(EstadoAprobacion.PENDIENTE)
                .stream().map(empresa -> new EmpresaPendienteResponse(empresa.getIdEmpresa(), empresa.getRazonSocial(),
                        empresa.getCuit(), empresa.getRepresentanteLegal(), empresa.getUsuario().getNombreCompleto(),
                        empresa.getUsuario().getEmail(), empresa.getTipoEmpresa(), empresa.getFechaSolicitud()))
                .toList();
    }

    @Transactional
    public void resolver(Long idEmpresa, String emailAdmin, String decision, String motivo) {
        Empresa empresa = empresas.findByIdForUpdate(idEmpresa)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la solicitud de empresa."));
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.PENDIENTE) {
            throw error(HttpStatus.CONFLICT, "La solicitud de esta empresa ya fue resuelta.");
        }
        Usuario admin = usuarios.findFirstByEmailIgnoreCase(emailAdmin)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró el administrador de la sesión."));
        String motivoLimpio = motivo == null ? "" : motivo.strip();
        if ("RECHAZAR".equalsIgnoreCase(decision) && motivoLimpio.isEmpty()) {
            throw error(HttpStatus.BAD_REQUEST, "Indicá el motivo del rechazo.");
        }
        if (motivoLimpio.length() > 255) {
            throw error(HttpStatus.BAD_REQUEST, "El motivo admite hasta 255 caracteres.");
        }
        if (!"APROBAR".equalsIgnoreCase(decision) && !"RECHAZAR".equalsIgnoreCase(decision)) {
            throw error(HttpStatus.BAD_REQUEST, "La decisión debe ser APROBAR o RECHAZAR.");
        }

        boolean aprobada = "APROBAR".equalsIgnoreCase(decision);
        empresa.setEstadoAprobacion(aprobada ? EstadoAprobacion.APROBADA : EstadoAprobacion.RECHAZADA);
        empresa.setAdminAprobador(admin);
        empresa.setFechaAprobacion(LocalDateTime.now());
        empresa.setMotivoRechazo(aprobada ? null : motivoLimpio);
        empresa.getUsuario().setEstado(aprobada ? "ACTIVO" : "RECHAZADO");
        empresas.save(empresa);
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
