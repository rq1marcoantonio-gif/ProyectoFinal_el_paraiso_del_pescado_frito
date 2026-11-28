package com.marco.proyecto_final.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.marco.proyecto_final.model.Plato;
import com.marco.proyecto_final.repository.PlatoRepository;

import jakarta.servlet.http.HttpSession;

// El "carrito" del cliente: vive en su sesion (idplato -> cantidad) mientras escoge sus platos.
// Los precios NUNCA se guardan en el carrito: siempre se leen de la tabla platos de MySQL,
// asi nadie puede cambiar un precio desde el navegador.
@Service
public class CarritoServicio {

    public static final String ATRIBUTO = "carrito";
    public static final int MAXIMO_POR_PLATO = 20;

    private final PlatoRepository platoRepository;

    public CarritoServicio(PlatoRepository platoRepository) {
        this.platoRepository = platoRepository;
    }

    // ---- lo que ve la pantalla: una linea por plato
    public static class Linea {
        private final Plato plato;
        private final int cantidad;
        private final BigDecimal subtotal;

        public Linea(Plato plato, int cantidad) {
            this.plato = plato;
            this.cantidad = cantidad;
            this.subtotal = plato.getPrecio().multiply(BigDecimal.valueOf(cantidad));
        }

        public Plato getPlato() {
            return plato;
        }

        public int getCantidad() {
            return cantidad;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }
    }

    public static class Resumen {
        private final List<Linea> lineas;
        private final BigDecimal total;
        private final int cantidadPlatos;

        public Resumen(List<Linea> lineas) {
            this.lineas = lineas;
            BigDecimal suma = BigDecimal.ZERO;
            int platos = 0;
            for (Linea l : lineas) {
                suma = suma.add(l.getSubtotal());
                platos += l.getCantidad();
            }
            this.total = suma;
            this.cantidadPlatos = platos;
        }

        public List<Linea> getLineas() {
            return lineas;
        }

        public BigDecimal getTotal() {
            return total;
        }

        public int getCantidadPlatos() {
            return cantidadPlatos;
        }

        public boolean isVacio() {
            return lineas.isEmpty();
        }
    }

    @SuppressWarnings("unchecked")
    public Map<Integer, Integer> obtener(HttpSession sesion) {
        Object actual = sesion.getAttribute(ATRIBUTO);
        if (actual instanceof Map) {
            return (Map<Integer, Integer>) actual;
        }
        Map<Integer, Integer> nuevo = new LinkedHashMap<>();
        sesion.setAttribute(ATRIBUTO, nuevo);
        return nuevo;
    }

    // suma "cantidad" platos del idplato; devuelve el nombre del plato para el mensaje
    public String agregar(HttpSession sesion, Integer idplato, int cantidad) {
        Plato plato = (idplato == null) ? null : platoRepository.findById(idplato).orElse(null);
        if (plato == null || !Boolean.TRUE.equals(plato.getDisponible())) {
            throw new IllegalArgumentException("Ese plato no está disponible por ahora.");
        }
        if (cantidad < 1) {
            throw new IllegalArgumentException("La cantidad debe ser de 1 en adelante.");
        }
        Map<Integer, Integer> carrito = obtener(sesion);
        int nueva = carrito.getOrDefault(idplato, 0) + cantidad;
        if (nueva > MAXIMO_POR_PLATO) {
            throw new IllegalArgumentException("Puedes pedir hasta " + MAXIMO_POR_PLATO + " unidades de cada plato.");
        }
        carrito.put(idplato, nueva);
        return plato.getNombre();
    }

    // sube o baja en 1 la cantidad de un plato que ya esta en el carrito
    public void cambiar(HttpSession sesion, Integer idplato, int cambio) {
        Map<Integer, Integer> carrito = obtener(sesion);
        Integer actual = carrito.get(idplato);
        if (actual == null) {
            return;
        }
        int nueva = actual + cambio;
        if (nueva <= 0) {
            carrito.remove(idplato);
        } else if (nueva <= MAXIMO_POR_PLATO) {
            carrito.put(idplato, nueva);
        }
    }

    public void quitar(HttpSession sesion, Integer idplato) {
        obtener(sesion).remove(idplato);
    }

    public void vaciar(HttpSession sesion) {
        obtener(sesion).clear();
    }

    // arma el resumen con los datos ACTUALES de MySQL; si un plato dejo de estar disponible, se saca solo
    public Resumen resumen(HttpSession sesion) {
        Map<Integer, Integer> carrito = obtener(sesion);
        List<Linea> lineas = new ArrayList<>();
        List<Integer> aQuitar = new ArrayList<>();
        for (Map.Entry<Integer, Integer> e : carrito.entrySet()) {
            Plato plato = platoRepository.findById(e.getKey()).orElse(null);
            if (plato == null || !Boolean.TRUE.equals(plato.getDisponible())) {
                aQuitar.add(e.getKey());
            } else {
                lineas.add(new Linea(plato, e.getValue()));
            }
        }
        for (Integer id : aQuitar) {
            carrito.remove(id);
        }
        return new Resumen(lineas);
    }
}
