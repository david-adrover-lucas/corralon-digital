package com.corralon_digital.corralon_digital.dto.flujo;

import java.time.LocalDateTime;
import java.util.List;

public record ListaMaterialResponse(Long idLista, String nombre, String origen, LocalDateTime fechaCreacion,
        Long idSolicitudCotizacion, String estadoSolicitudCotizacion,
        LocalDateTime fechaSolicitudCotizacion, List<ItemListaResponse> items) {}
