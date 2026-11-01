package com.avance_3_marco_refulio.crud.model;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name="reservas")
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idreserva;

    @Column(name="idcliente", nullable = false)
    private Integer idcliente;

    @Column(name="idmesa", nullable = false)
    private Integer idmesa;

    @Column(name="fecha", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    @Column(name="hora", nullable = false)
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    @Column(name="comensales", nullable = false)
    private Integer comensales;

    @Column(name="motivo", nullable = false, length = 40)
    private String motivo;

    @Column(name="contacto", nullable = false, length = 150)
    private String contacto;

    @Column(name="estado", nullable = false, length = 20)
    private String estado = "Pendiente";

    //metodos de lectura y escritura
    public Integer getIdreserva() {
        return idreserva;
    }
    public void setIdreserva(Integer idreserva) {
        this.idreserva = idreserva;
    }
    public Integer getIdcliente() {
        return idcliente;
    }
    public void setIdcliente(Integer idcliente) {
        this.idcliente = idcliente;
    }
    public Integer getIdmesa() {
        return idmesa;
    }
    public void setIdmesa(Integer idmesa) {
        this.idmesa = idmesa;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }
    public LocalTime getHora() {
        return hora;
    }
    public void setHora(LocalTime hora) {
        this.hora = hora;
    }
    public Integer getComensales() {
        return comensales;
    }
    public void setComensales(Integer comensales) {
        this.comensales = comensales;
    }
    public String getMotivo() {
        return motivo;
    }
    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
    public String getContacto() {
        return contacto;
    }
    public void setContacto(String contacto) {
        this.contacto = contacto;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
