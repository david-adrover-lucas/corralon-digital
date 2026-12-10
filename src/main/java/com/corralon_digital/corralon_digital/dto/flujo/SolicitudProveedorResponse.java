package com.corralon_digital.corralon_digital.dto.flujo;

import java.time.LocalDateTime;
import java.util.List;

public record SolicitudProveedorResponse(Long idSolicitud, String nombreLista, String comprador,
        LocalDateTime fechaSolicitud, List<ItemListaResponse> items) {}
