package com.corralon_digital.corralon_digital.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cotizacion_proveedor")
public class CotizacionProveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cotizacion")
    private Long idCotizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_solicitud")
    private SolicitudCotizacion solicitud;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empresa_proveedor")
    private Empresa empresaProveedor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_beneficio")
    private Beneficio beneficio;

    @Column(name = "horas_validez")
    private Integer horasValidez;

    @Column(name = "fecha_expiracion")
    private LocalDateTime fechaExpiracion;

    @Column(name = "subtotal", precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "monto_descuento", precision = 14, scale = 2)
    private BigDecimal montoDescuento;

    @Column(name = "total", precision = 14, scale = 2)
    private BigDecimal total;

    @Column(name = "estado")
    private String estado;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    public CotizacionProveedor() {
    }

public CotizacionProveedor(SolicitudCotizacion solicitud, Empresa empresaProveedor, Beneficio beneficio, Integer horasValidez, LocalDateTime fechaExpiracion, BigDecimal subtotal, BigDecimal montoDescuento, BigDecimal total, String estado) {
        this.solicitud = solicitud;
        this.empresaProveedor = empresaProveedor;
        this.beneficio = beneficio;
        this.horasValidez = horasValidez;
        this.fechaExpiracion = fechaExpiracion;
        this.subtotal = subtotal;
        this.montoDescuento = montoDescuento;
        this.total = total;
        this.estado = estado;
    }

    public Long getIdCotizacion() {
        return idCotizacion;
    }

    public void setIdCotizacion(Long idCotizacion) {
        this.idCotizacion = idCotizacion;
    }

    public SolicitudCotizacion getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudCotizacion solicitud) {
        this.solicitud = solicitud;
    }

    public Empresa getEmpresaProveedor() {
        return empresaProveedor;
    }

    public void setEmpresaProveedor(Empresa empresaProveedor) {
        this.empresaProveedor = empresaProveedor;
    }

    public Beneficio getBeneficio() {
        return beneficio;
    }

    public void setBeneficio(Beneficio beneficio) {
        this.beneficio = beneficio;
    }

    public Integer getHorasValidez() {
        return horasValidez;
    }

    public void setHorasValidez(Integer horasValidez) {
        this.horasValidez = horasValidez;
    }

    public LocalDateTime getFechaExpiracion() {
        return fechaExpiracion;
    }

    public void setFechaExpiracion(LocalDateTime fechaExpiracion) {
        this.fechaExpiracion = fechaExpiracion;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getMontoDescuento() {
        return montoDescuento;
    }

    public void setMontoDescuento(BigDecimal montoDescuento) {
        this.montoDescuento = montoDescuento;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaRespuesta() { return fechaRespuesta; }

    public void setFechaRespuesta(LocalDateTime fechaRespuesta) { this.fechaRespuesta = fechaRespuesta; }

}
