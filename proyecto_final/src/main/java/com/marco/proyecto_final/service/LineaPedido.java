package com.marco.proyecto_final.service;

import java.math.BigDecimal;

// Una fila del detalle de un pedido tal como se muestra en pantalla (con el nombre del plato)
public class LineaPedido {

    private final Integer iddetalle;
    private final Integer idplato;
    private final String plato;
    private final int cantidad;
    private final BigDecimal precio;
    private final BigDecimal subtotal;

    public LineaPedido(Integer iddetalle, Integer idplato, String plato, int cantidad, BigDecimal precio, BigDecimal subtotal) {
        this.iddetalle = iddetalle;
        this.idplato = idplato;
        this.plato = plato;
        this.cantidad = cantidad;
        this.precio = precio;
        this.subtotal = subtotal;
    }

    public Integer getIddetalle() {
        return iddetalle;
    }

    public Integer getIdplato() {
        return idplato;
    }

    public String getPlato() {
        return plato;
    }

    public int getCantidad() {
        return cantidad;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
