package com.marco.proyecto_final.service;

import java.util.ArrayList;
import java.util.List;

// Todos los datos que lleva la boleta, ya listos para mostrarse (textos formateados).
// La misma clase alimenta la boleta en pantalla (boleta.html) y el PDF (BoletaPdf).
public class BoletaDatos {

    public static final String NEGOCIO = "El Paraíso del Pescado Frito";
    public static final String LEMA = "Comida marina, sabor de barrio";
    public static final String CONTACTO = "Pedidos y reservas: 997 912 254 · Atención todos los días de 6:00 pm a 11:30 pm";

    // una fila de la tabla de platos
    public static class Linea {
        private final int numero;
        private final String plato;
        private final int cantidad;
        private final String precio;
        private final String importe;

        public Linea(int numero, String plato, int cantidad, String precio, String importe) {
            this.numero = numero;
            this.plato = plato;
            this.cantidad = cantidad;
            this.precio = precio;
            this.importe = importe;
        }

        public int getNumero() {
            return numero;
        }

        public String getPlato() {
            return plato;
        }

        public int getCantidad() {
            return cantidad;
        }

        public String getPrecio() {
            return precio;
        }

        public String getImporte() {
            return importe;
        }
    }

    private String numeroBoleta;
    private String estado;
    private Integer idpedido;
    private String numeroPedido;
    private String clienteNombre;
    private String dni;
    private String telefono;
    private String correo;
    private String direccionEntrega;
    private String zona;
    private String metodoPago;
    private String fechaPedido;
    private String fechaEntrega;
    private final List<Linea> lineas = new ArrayList<>();
    private int cantidadPlatos;
    private String subtotal;
    private String igv;
    private String total;
    private String emitida;

    public String getNegocio() {
        return NEGOCIO;
    }

    public String getLema() {
        return LEMA;
    }

    public String getContacto() {
        return CONTACTO;
    }

    public String getNumeroBoleta() {
        return numeroBoleta;
    }

    public void setNumeroBoleta(String numeroBoleta) {
        this.numeroBoleta = numeroBoleta;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Integer getIdpedido() {
        return idpedido;
    }

    public void setIdpedido(Integer idpedido) {
        this.idpedido = idpedido;
    }

    public String getNumeroPedido() {
        return numeroPedido;
    }

    public void setNumeroPedido(String numeroPedido) {
        this.numeroPedido = numeroPedido;
    }

    public String getClienteNombre() {
        return clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccionEntrega() {
        return direccionEntrega;
    }

    public void setDireccionEntrega(String direccionEntrega) {
        this.direccionEntrega = direccionEntrega;
    }

    public String getZona() {
        return zona;
    }

    public void setZona(String zona) {
        this.zona = zona;
    }

    public String getMetodoPago() {
        return metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago;
    }

    public String getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(String fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(String fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public List<Linea> getLineas() {
        return lineas;
    }

    public int getCantidadPlatos() {
        return cantidadPlatos;
    }

    public void setCantidadPlatos(int cantidadPlatos) {
        this.cantidadPlatos = cantidadPlatos;
    }

    public String getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(String subtotal) {
        this.subtotal = subtotal;
    }

    public String getIgv() {
        return igv;
    }

    public void setIgv(String igv) {
        this.igv = igv;
    }

    public String getTotal() {
        return total;
    }

    public void setTotal(String total) {
        this.total = total;
    }

    public String getEmitida() {
        return emitida;
    }

    public void setEmitida(String emitida) {
        this.emitida = emitida;
    }
}
