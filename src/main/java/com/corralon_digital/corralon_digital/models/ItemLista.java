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
@Table(name = "item_lista")
public class ItemLista {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item_lista")
    private Long idItemLista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lista")
    private ListaMateriales lista;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "nombre_producto", length = 200)
    private String nombreProducto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_unidad")
    private UnidadMedida unidad;

    @Column(name = "cantidad", precision = 14, scale = 4)
    private BigDecimal cantidad;

    @Column(name = "observaciones")
    private String observaciones;

    public ItemLista() {
    }

public ItemLista(ListaMateriales lista, Producto producto, BigDecimal cantidad, String observaciones) {
        this.lista = lista;
        this.producto = producto;
        this.cantidad = cantidad;
        this.observaciones = observaciones;
    }

    public Long getIdItemLista() {
        return idItemLista;
    }

    public void setIdItemLista(Long idItemLista) {
        this.idItemLista = idItemLista;
    }

    public ListaMateriales getLista() {
        return lista;
    }

    public void setLista(ListaMateriales lista) {
        this.lista = lista;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public String getNombreProducto() { return nombreProducto; }

    public void setNombreProducto(String nombreProducto) { this.nombreProducto = nombreProducto; }

    public UnidadMedida getUnidad() { return unidad; }

    public void setUnidad(UnidadMedida unidad) { this.unidad = unidad; }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

}
