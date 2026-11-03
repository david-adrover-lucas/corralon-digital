package com.corralon_digital.corralon_digital.models;

import java.math.BigDecimal;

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
@Table(name = "beneficio")
public class Beneficio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_beneficio")
    private Long idBeneficio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_empresa_proveedor")
    private Empresa empresa;

    @Column(name = "tipo")
    private String tipo;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "valor", precision = 14, scale = 2)
    private BigDecimal valor;

    @Column(name = "es_porcentaje")
    private Boolean esPorcentaje;

    @Column(name = "condicion_monto_minimo", precision = 14, scale = 2)
    private BigDecimal condicionMontoMinimo;

    public Beneficio() {
    }

    public Beneficio(Empresa empresa, String tipo, String descripcion, BigDecimal valor, Boolean esPorcentaje, BigDecimal condicionMontoMinimo) {
        this.empresa = empresa;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.valor = valor;
        this.esPorcentaje = esPorcentaje;
        this.condicionMontoMinimo = condicionMontoMinimo;
    }

    public Long getIdBeneficio() {
        return idBeneficio;
    }

    public void setIdBeneficio(Long idBeneficio) {
        this.idBeneficio = idBeneficio;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public void setEmpresa(Empresa empresa) {
        this.empresa = empresa;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Boolean getEsPorcentaje() {
        return esPorcentaje;
    }

    public void setEsPorcentaje(Boolean esPorcentaje) {
        this.esPorcentaje = esPorcentaje;
    }

    public BigDecimal getCondicionMontoMinimo() {
        return condicionMontoMinimo;
    }

    public void setCondicionMontoMinimo(BigDecimal condicionMontoMinimo) {
        this.condicionMontoMinimo = condicionMontoMinimo;
    }

}
