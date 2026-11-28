package com.marco.proyecto_final.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.format.annotation.DateTimeFormat;

@Entity
@Table(name="pedidos")
public class Pedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idpedido;

    @Column(name="idcliente", nullable = false)
    private Integer idcliente;

    @Column(name="fecha_pedido", nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime fechaPedido = LocalDateTime.now();

    @Column(name="estado", nullable = false, length = 20)
    private String estado = "Recibido";

    @Column(name="direccion_entrega", nullable = false, length = 200)
    private String direccionEntrega;

    @Column(name="telefono", nullable = false, length = 20)
    private String telefono;

    @Column(name="metodo_pago", nullable = false, length = 40)
    private String metodoPago = "Efectivo contra entrega";

    @Column(name="tiempo_estimado", nullable = false, length = 30)
    private String tiempoEstimado = "35-45 min";

    @Column(name="total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
    // se llena cuando el administrador marca el pedido como Entregado y se genera la boleta
    @Column(name="fecha_entrega")
    private LocalDateTime fechaEntrega;

    // punto exacto elegido en el mapa, guardado como "latitud,longitud" (opcional)
    @Column(name="ubicacion", length = 60)
    private String ubicacion;

    //metodos de lectura y escritura
    public Integer getIdpedido() {
        return idpedido;
    }
    public void setIdpedido(Integer idpedido) {
        this.idpedido = idpedido;
    }
    public Integer getIdcliente() {
        return idcliente;
    }
    public void setIdcliente(Integer idcliente) {
        this.idcliente = idcliente;
    }
    public LocalDateTime getFechaPedido() {
        return fechaPedido;
    }
    public void setFechaPedido(LocalDateTime fechaPedido) {
        this.fechaPedido = fechaPedido;
    }
    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }
    public String getDireccionEntrega() {
        return direccionEntrega;
    }
    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }
    public String getTelefono() {
        return telefono;
    }
    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
    public String getMetodoPago() {
        return metodoPago;
    }
    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }
    public String getTiempoEstimado() {
        return tiempoEstimado;
    }
    public void setTiempoEstimado(String tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }
    public BigDecimal getTotal() {
        return total;
    }
    public void setTotal(BigDecimal total) {
        this.total = total;
    }
    public String getUbicacion() {
        return ubicacion;
    }
    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }
    public LocalDateTime getFechaEntrega() {
        return fechaEntrega;
    }
    public void setFechaEntrega(LocalDateTime fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    // solo para mostrar en pantalla: 00124 (no es una columna de la tabla)
    public String getNumero() {
        return idpedido == null ? "" : String.format("%05d", idpedido);
    }
}
