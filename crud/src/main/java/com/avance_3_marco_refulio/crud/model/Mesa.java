package com.avance_3_marco_refulio.crud.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name="mesas")
public class Mesa {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idmesa;

    @Column(name="numero", nullable = false)
    private Integer numero;

    @Column(name="capacidad", nullable = false)
    private Integer capacidad;

    @Column(name="estado", nullable = false, length = 20)
    private String estado = "Libre";

    //metodos de lectura y escritura
    public Integer getIdmesa() {
        return idmesa;
    }
    public void setIdmesa(Integer idmesa) {
        this.idmesa = idmesa;
    }
    public Integer getNumero() {
        return numero;
    }
    public void setNumero(Integer numero) {
        this.numero = numero;
    }
    public Integer getCapacidad() {
        return capacidad;
    }
    public void setCapacidad(Integer capacidad) {
        this.capacidad = capacidad;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
