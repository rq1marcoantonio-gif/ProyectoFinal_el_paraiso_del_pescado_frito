package com.avance_3_marco_refulio.crud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="zonas")
public class Zona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idzona;

    @Column(name="nombre", nullable = false, length = 60)
    private String nombre;

    //metodos de lectura y escritura
    public Integer getIdzona() {
        return idzona;
    }
    public void setIdzona(Integer idzona) {
        this.idzona = idzona;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
