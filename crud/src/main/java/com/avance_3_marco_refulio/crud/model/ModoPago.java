package com.avance_3_marco_refulio.crud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="modos_pago")
public class ModoPago {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idmodo;

    @Column(name="nombre", nullable = false, length = 40)
    private String nombre;

    //metodos de lectura y escritura
    public Integer getIdmodo() {
        return idmodo;
    }
    public void setIdmodo(Integer idmodo) {
        this.idmodo = idmodo;
    }
    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
