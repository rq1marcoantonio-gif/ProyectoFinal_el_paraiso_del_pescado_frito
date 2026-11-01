package com.avance_3_marco_refulio.crud.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="platos")
public class Plato {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idplato;

    @Column(name="idcategoria", nullable = false)
    private Integer idcategoria;

    @Column(name="nombre", nullable = false, length = 80)
    private String nombre;

    @Column(name="descripcion", nullable = false, length = 200)
    private String descripcion;

    @Column(name="precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name="imagen", nullable = false, length = 150)
    private String imagen;

    @Column(name="disponible", nullable = false)
    private Boolean disponible = true;

    //metodos de lectura y escritura
    public Integer getIdplato() {
        return idplato;
    }
    public void setIdplato(Integer idplato) {
        this.idplato = idplato;
    }
    public Integer getIdcategoria() {
        return idcategoria;
    }
    public void setIdcategoria(Integer idcategoria) {
        this.idcategoria = idcategoria;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
    public String getDescripcion() {
        return descripcion;
    }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
    public BigDecimal getPrecio() {
        return precio;
    }
    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
    public String getImagen() {
        return imagen;
    }
    public void setImagen(String imagen) {
        this.imagen = imagen;
    }
    public Boolean getDisponible() {
        return disponible;
    }
    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}
