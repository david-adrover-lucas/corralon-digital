package com.corralon_digital.corralon_digital.dto.soporte;

import java.time.LocalDateTime;
import java.util.List;

public record ConversacionSoporteResponse(Long idConversacion, Long idUsuario, String nombreUsuario,
        String emailUsuario, String categoria, String estado, String asunto, LocalDateTime fechaCreacion,
        LocalDateTime fechaActualizacion, List<MensajeResponse> mensajes) {
    public record MensajeResponse(Long idMensaje, Long idAutor, String nombreAutor, boolean enviadoPorSoporte,
            String mensaje, LocalDateTime fechaCreacion) { }
}
