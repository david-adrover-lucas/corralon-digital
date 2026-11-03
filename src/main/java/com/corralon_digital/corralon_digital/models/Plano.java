package com.corralon_digital.corralon_digital.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "plano")
public class Plano {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plano")
    private Long idPlano;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_lista", unique = true)
    private ListaMateriales lista;

    @Column(name = "url_archivo")
    private String urlArchivo;

    @Column(name = "estado_procesamiento")
    private String estadoProcesamiento;

    @Column(name = "resultado_json", columnDefinition = "TEXT")
    private String resultadoJson;

    @Column(name = "mensaje_error", columnDefinition = "TEXT")
    private String mensajeError;

    public Plano() {
    }

    public Plano(ListaMateriales lista, String urlArchivo, String estadoProcesamiento, String resultadoJson, String mensajeError) {
        this.lista = lista;
        this.urlArchivo = urlArchivo;
        this.estadoProcesamiento = estadoProcesamiento;
        this.resultadoJson = resultadoJson;
        this.mensajeError = mensajeError;
    }

    public Long getIdPlano() {
        return idPlano;
    }

    public void setIdPlano(Long idPlano) {
        this.idPlano = idPlano;
    }

    public ListaMateriales getLista() {
        return lista;
    }

    public void setLista(ListaMateriales lista) {
        this.lista = lista;
    }

    public String getUrlArchivo() {
        return urlArchivo;
    }

    public void setUrlArchivo(String urlArchivo) {
        this.urlArchivo = urlArchivo;
    }

    public String getEstadoProcesamiento() {
        return estadoProcesamiento;
    }

    public void setEstadoProcesamiento(String estadoProcesamiento) {
        this.estadoProcesamiento = estadoProcesamiento;
    }

    public String getResultadoJson() {
        return resultadoJson;
    }

    public void setResultadoJson(String resultadoJson) {
        this.resultadoJson = resultadoJson;
    }

    public String getMensajeError() {
        return mensajeError;
    }

    public void setMensajeError(String mensajeError) {
        this.mensajeError = mensajeError;
    }

}
