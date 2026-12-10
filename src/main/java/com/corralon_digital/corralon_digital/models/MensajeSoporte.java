package com.corralon_digital.corralon_digital.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "mensaje_soporte")
public class MensajeSoporte {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Long idMensaje;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_conversacion", nullable = false)
    private ConversacionSoporte conversacion;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "id_usuario_autor", nullable = false)
    private Usuario autor;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String mensaje;
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist void crearFecha() { if (fechaCreacion == null) fechaCreacion = LocalDateTime.now(); }
    public Long getIdMensaje() { return idMensaje; }
    public ConversacionSoporte getConversacion() { return conversacion; }
    public void setConversacion(ConversacionSoporte conversacion) { this.conversacion = conversacion; }
    public Usuario getAutor() { return autor; }
    public void setAutor(Usuario autor) { this.autor = autor; }
    public String getMensaje() { return mensaje; }
    public void setMensaje(String mensaje) { this.mensaje = mensaje; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
}
