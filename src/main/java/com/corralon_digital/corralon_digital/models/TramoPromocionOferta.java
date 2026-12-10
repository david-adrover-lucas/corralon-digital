package com.corralon_digital.corralon_digital.models;

import java.math.BigDecimal;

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
@Table(name = "tramo_promocion_oferta")
public class TramoPromocionOferta {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tramo")
    private Long idTramo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promocion", nullable = false)
    private PromocionOferta promocion;

    @Column(name = "minimo_cantidad", precision = 14, scale = 4)
    private BigDecimal minimoCantidad;

    @Column(name = "minimo_importe", precision = 14, scale = 2)
    private BigDecimal minimoImporte;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_beneficio", nullable = false)
    private TipoBeneficioPromocion tipoBeneficio;

    @Column(name = "valor", nullable = false, precision = 14, scale = 2)
    private BigDecimal valor;

    public Long getIdTramo() { return idTramo; }
    public PromocionOferta getPromocion() { return promocion; }
    public void setPromocion(PromocionOferta promocion) { this.promocion = promocion; }
    public BigDecimal getMinimoCantidad() { return minimoCantidad; }
    public void setMinimoCantidad(BigDecimal minimoCantidad) { this.minimoCantidad = minimoCantidad; }
    public BigDecimal getMinimoImporte() { return minimoImporte; }
    public void setMinimoImporte(BigDecimal minimoImporte) { this.minimoImporte = minimoImporte; }
    public TipoBeneficioPromocion getTipoBeneficio() { return tipoBeneficio; }
    public void setTipoBeneficio(TipoBeneficioPromocion tipoBeneficio) { this.tipoBeneficio = tipoBeneficio; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
