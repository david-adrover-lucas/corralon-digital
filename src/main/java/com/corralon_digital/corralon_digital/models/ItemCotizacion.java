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
@Table(name = "item_cotizacion")
public class ItemCotizacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_cotizacion")
    private Long idItemCotizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_cotizacion")
    private CotizacionProveedor cotizacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_item_lista")
    private ItemLista itemLista;

    @Column(name = "cantidad_cotizada", precision = 14, scale = 4)
    private BigDecimal cantidadCotizada;

    @Column(name = "precio_unitario", precision = 14, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "subtotal_item", precision = 14, scale = 2)
    private BigDecimal subtotalItem;

    public ItemCotizacion() {
    }

public ItemCotizacion(CotizacionProveedor cotizacion, ItemLista itemLista, BigDecimal cantidadCotizada, BigDecimal precioUnitario, BigDecimal subtotalItem) {
        this.cotizacion = cotizacion;
        this.itemLista = itemLista;
        this.cantidadCotizada = cantidadCotizada;
        this.precioUnitario = precioUnitario;
        this.subtotalItem = subtotalItem;
    }

    public Long getIdItemCotizacion() {
        return idItemCotizacion;
    }

    public void setIdItemCotizacion(Long idItemCotizacion) {
        this.idItemCotizacion = idItemCotizacion;
    }

    public CotizacionProveedor getCotizacion() {
        return cotizacion;
    }

    public void setCotizacion(CotizacionProveedor cotizacion) {
        this.cotizacion = cotizacion;
    }

    public ItemLista getItemLista() {
        return itemLista;
    }

    public void setItemLista(ItemLista itemLista) {
        this.itemLista = itemLista;
    }

    public BigDecimal getCantidadCotizada() {
        return cantidadCotizada;
    }

    public void setCantidadCotizada(BigDecimal cantidadCotizada) {
        this.cantidadCotizada = cantidadCotizada;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getSubtotalItem() {
        return subtotalItem;
    }

    public void setSubtotalItem(BigDecimal subtotalItem) {
        this.subtotalItem = subtotalItem;
    }

}
