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
@Table(name = "item_orden")
public class ItemOrden {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_orden")
    private Long idItemOrden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_orden")
    private OrdenProveedor orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_oferta")
    private OfertaProveedor oferta;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_promocion_aplicada")
    private PromocionOferta promocionAplicada;

    @Column(name = "cantidad", precision = 14, scale = 4)
    private BigDecimal cantidad;

    @Column(name = "precio_unitario", precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "precio_base_unitario", precision = 14, scale = 2)
    private BigDecimal precioBaseUnitario;

    @Column(name = "subtotal", precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "descuento_total", precision = 14, scale = 2, nullable = false)
    private BigDecimal descuentoTotal = BigDecimal.ZERO;

    @Column(name = "promocion_aplicada", length = 255)
    private String descripcionPromocionAplicada;

    public ItemOrden() {
    }

    public ItemOrden(OrdenProveedor orden, Producto producto, BigDecimal cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
        this.orden = orden;
        this.producto = producto;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = subtotal;
    }

    public Long getIdItemOrden() {
        return idItemOrden;
    }

    public void setIdItemOrden(Long idItemOrden) {
        this.idItemOrden = idItemOrden;
    }

    public OrdenProveedor getOrden() {
        return orden;
    }

    public void setOrden(OrdenProveedor orden) {
        this.orden = orden;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public OfertaProveedor getOferta() { return oferta; }

    public void setOferta(OfertaProveedor oferta) { this.oferta = oferta; }

    public PromocionOferta getPromocionAplicada() { return promocionAplicada; }

    public void setPromocionAplicada(PromocionOferta promocionAplicada) { this.promocionAplicada = promocionAplicada; }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getPrecioBaseUnitario() { return precioBaseUnitario; }

    public void setPrecioBaseUnitario(BigDecimal precioBaseUnitario) { this.precioBaseUnitario = precioBaseUnitario; }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDescuentoTotal() { return descuentoTotal; }

    public void setDescuentoTotal(BigDecimal descuentoTotal) { this.descuentoTotal = descuentoTotal; }

    public String getDescripcionPromocionAplicada() { return descripcionPromocionAplicada; }

    public void setDescripcionPromocionAplicada(String descripcionPromocionAplicada) {
        this.descripcionPromocionAplicada = descripcionPromocionAplicada;
    }

}
