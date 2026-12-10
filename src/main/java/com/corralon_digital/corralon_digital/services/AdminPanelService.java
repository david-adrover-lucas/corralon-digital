package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.corralon_digital.corralon_digital.dto.admin.AdminPanelResponse;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.OrdenProveedorRepository;
import com.corralon_digital.corralon_digital.repository.SolicitudCambioEmpresaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class AdminPanelService {
    private static final int DIAS_EN_GRAFICO = 14;
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Argentina/Buenos_Aires");

    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final SolicitudCambioEmpresaRepository cambiosEmpresa;
    private final OrdenProveedorRepository ordenes;

    public AdminPanelService(UsuarioRepository usuarios, EmpresaRepository empresas,
            SolicitudCambioEmpresaRepository cambiosEmpresa, OrdenProveedorRepository ordenes) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.cambiosEmpresa = cambiosEmpresa;
        this.ordenes = ordenes;
    }

    @Transactional(readOnly = true)
    public AdminPanelResponse resumen() {
        LocalDate hoy = LocalDate.now(ZONA_HORARIA);
        LocalDate desde = hoy.minusDays(DIAS_EN_GRAFICO - 1L);
        LocalDate hasta = hoy.plusDays(1);
        Map<LocalDate, OrdenProveedorRepository.VolumenDiarioProjection> agregados = new HashMap<>();
        ordenes.volumenDiario(desde.atStartOfDay(), hasta.atStartOfDay()).forEach(registro ->
                agregados.put(LocalDate.parse(registro.getFecha()), registro));

        List<AdminPanelResponse.VolumenDiario> volumenDiario = new ArrayList<>();
        for (LocalDate fecha = desde; !fecha.isAfter(hoy); fecha = fecha.plusDays(1)) {
            var registro = agregados.get(fecha);
            volumenDiario.add(new AdminPanelResponse.VolumenDiario(fecha,
                    registro == null || registro.getCantidadPedidos() == null ? 0 : registro.getCantidadPedidos(),
                    registro == null || registro.getMontoPedidos() == null ? BigDecimal.ZERO : registro.getMontoPedidos()));
        }

        return new AdminPanelResponse(
                empresas.countByEstadoAprobacion(EstadoAprobacion.PENDIENTE),
                cambiosEmpresa.countByEstado(EstadoAprobacion.PENDIENTE),
                List.of(
                        new AdminPanelResponse.UsuarioActivoPorRol("COMPRADOR", usuarios.contarActivosPorRol("COMPRADOR")),
                        new AdminPanelResponse.UsuarioActivoPorRol("PROVEEDOR", usuarios.contarActivosPorRol("PROVEEDOR")),
                        new AdminPanelResponse.UsuarioActivoPorRol("ADMIN", usuarios.contarActivosPorRol("ADMIN"))),
                volumenDiario);
    }
}
