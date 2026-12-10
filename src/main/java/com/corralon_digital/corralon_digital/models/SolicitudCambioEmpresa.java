package com.corralon_digital.corralon_digital.models;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "solicitud_cambio_empresa")
public class SolicitudCambioEmpresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_solicitud_cambio")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_empresa", nullable = false)
    private Empresa empresa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_usuario_solicitante", nullable = false)
    private Usuario solicitante;

    @Column(name = "razon_social", nullable = false, length = 200)
    private String razonSocial;

    @Column(name = "cuit", nullable = false, length = 13)
    private String cuit;

    @Enumerated(EnumType.STRING)
    @Column(name = "condicion_iva", nullable = false, length = 30)
    private CondicionIVA condicionIva;

    @Column(name = "email_comercial", length = 150)
    private String emailComercial;

    @Column(name = "telefono_comercial", length = 30)
    private String telefonoComercial;

    @Column(name = "direccion_fiscal", nullable = false, length = 200)
    private String direccionFiscal;

    @Column(name = "direccion_comercial", length = 200)
    private String direccionComercial;

    @Column(name = "representante_legal", nullable = false, length = 150)
    private String representanteLegal;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoAprobacion estado = EstadoAprobacion.PENDIENTE;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDateTime fechaSolicitud = LocalDateTime.now();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin_resolutor")
    private Usuario administradorResolutor;

    @Column(name = "fecha_resolucion")
    private LocalDateTime fechaResolucion;

    @Column(name = "motivo_resolucion", length = 255)
    private String motivoResolucion;

    protected SolicitudCambioEmpresa() {}

    public SolicitudCambioEmpresa(Empresa empresa, Usuario solicitante, String razonSocial, String cuit,
            CondicionIVA condicionIva, String emailComercial, String telefonoComercial, String direccionFiscal,
            String direccionComercial, String representanteLegal) {
        this.empresa = empresa;
        this.solicitante = solicitante;
        this.razonSocial = razonSocial;
        this.cuit = cuit;
        this.condicionIva = condicionIva;
        this.emailComercial = emailComercial;
        this.telefonoComercial = telefonoComercial;
        this.direccionFiscal = direccionFiscal;
        this.direccionComercial = direccionComercial;
        this.representanteLegal = representanteLegal;
    }

    public Long getId() { return id; }
    public Empresa getEmpresa() { return empresa; }
    public Usuario getSolicitante() { return solicitante; }
    public String getRazonSocial() { return razonSocial; }
    public String getCuit() { return cuit; }
    public CondicionIVA getCondicionIva() { return condicionIva; }
    public String getEmailComercial() { return emailComercial; }
    public String getTelefonoComercial() { return telefonoComercial; }
    public String getDireccionFiscal() { return direccionFiscal; }
    public String getDireccionComercial() { return direccionComercial; }
    public String getRepresentanteLegal() { return representanteLegal; }
    public EstadoAprobacion getEstado() { return estado; }
    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public Usuario getAdministradorResolutor() { return administradorResolutor; }
    public LocalDateTime getFechaResolucion() { return fechaResolucion; }
    public String getMotivoResolucion() { return motivoResolucion; }

    public void resolver(EstadoAprobacion nuevoEstado, Usuario administrador, String motivo) {
        this.estado = nuevoEstado;
        this.administradorResolutor = administrador;
        this.fechaResolucion = LocalDateTime.now();
        this.motivoResolucion = motivo;
    }
}
