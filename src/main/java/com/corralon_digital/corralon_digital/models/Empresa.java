package com.corralon_digital.corralon_digital.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Entity
@Table(name = "empresa")
public class Empresa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Long idEmpresa;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", unique = true)
    private Usuario usuario;

    @Column(name = "razon_social")
    private String razonSocial;

    @Column(name = "cuit")
    private String cuit;

    @Enumerated(EnumType.STRING)
    @Column(name = "condicion_iva")
    private CondicionIVA condicionIva;

    @Column(name = "direccion_fiscal")
    private String direccionFiscal;

    @Column(name = "direccion_comercial")
    private String direccionComercial;

    @Column(name = "representante_legal")
    private String representanteLegal;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_empresa")
    private TipoEmpresa tipoEmpresa;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_aprobacion")
    private EstadoAprobacion estadoAprobacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_admin_aprobador")
    private Usuario adminAprobador;

    public Empresa() {
    }

    public Empresa(Usuario usuario, String razonSocial, String cuit, CondicionIVA condicionIva, String direccionFiscal, String direccionComercial, String representanteLegal, TipoEmpresa tipoEmpresa, EstadoAprobacion estadoAprobacion, Usuario adminAprobador) {
        this.usuario = usuario;
        this.razonSocial = razonSocial;
        this.cuit = cuit;
        this.condicionIva = condicionIva;
        this.direccionFiscal = direccionFiscal;
        this.direccionComercial = direccionComercial;
        this.representanteLegal = representanteLegal;
        this.tipoEmpresa = tipoEmpresa;
        this.estadoAprobacion = estadoAprobacion;
        this.adminAprobador = adminAprobador;
    }

    public Long getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(Long idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        this.razonSocial = razonSocial;
    }

    public String getCuit() {
        return cuit;
    }

    public void setCuit(String cuit) {
        this.cuit = cuit;
    }

    public CondicionIVA getCondicionIva() {
        return condicionIva;
    }

    public void setCondicionIva(CondicionIVA condicionIva) {
        this.condicionIva = condicionIva;
    }

    public String getDireccionFiscal() {
        return direccionFiscal;
    }

    public void setDireccionFiscal(String direccionFiscal) {
        this.direccionFiscal = direccionFiscal;
    }

    public String getDireccionComercial() {
        return direccionComercial;
    }

    public void setDireccionComercial(String direccionComercial) {
        this.direccionComercial = direccionComercial;
    }

    public String getRepresentanteLegal() {
        return representanteLegal;
    }

    public void setRepresentanteLegal(String representanteLegal) {
        this.representanteLegal = representanteLegal;
    }

    public TipoEmpresa getTipoEmpresa() {
        return tipoEmpresa;
    }

    public void setTipoEmpresa(TipoEmpresa tipoEmpresa) {
        this.tipoEmpresa = tipoEmpresa;
    }

    public EstadoAprobacion getEstadoAprobacion() {
        return estadoAprobacion;
    }

    public void setEstadoAprobacion(EstadoAprobacion estadoAprobacion) {
        this.estadoAprobacion = estadoAprobacion;
    }

    public Usuario getAdminAprobador() {
        return adminAprobador;
    }

    public void setAdminAprobador(Usuario adminAprobador) {
        this.adminAprobador = adminAprobador;
    }

}
