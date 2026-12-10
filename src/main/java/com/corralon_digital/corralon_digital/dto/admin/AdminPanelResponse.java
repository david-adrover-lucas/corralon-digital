package com.corralon_digital.corralon_digital.dto.admin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record AdminPanelResponse(
        long altasEmpresasPendientes,
        long cambiosEmpresaPendientes,
        List<UsuarioActivoPorRol> usuariosActivosPorRol,
        List<VolumenDiario> volumenDiario) {

    public record UsuarioActivoPorRol(String rol, long cantidad) {}

    public record VolumenDiario(LocalDate fecha, long cantidadPedidos, BigDecimal montoPedidos) {}
}
