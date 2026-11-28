package com.marco.proyecto_final.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.marco.proyecto_final.model.DetallePedido;
import com.marco.proyecto_final.model.ModoPago;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.model.Plato;
import com.marco.proyecto_final.repository.DetallePedidoRepository;
import com.marco.proyecto_final.repository.ModoPagoRepository;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.repository.PlatoRepository;

// Toda la logica de los pedidos en un solo lugar: la usan tanto el cliente (cuando pide desde la carta)
// como el administrador (cuando arma o entrega un pedido). Si algo no cumple las reglas se lanza una
// IllegalArgumentException con el mensaje que se le muestra a la persona.
@Service
public class PedidoServicio {

    public static final String RECIBIDO = "Recibido";
    public static final String PREPARANDO = "Preparando";
    public static final String EN_CAMINO = "En camino";
    public static final String ENTREGADO = "Entregado";
    public static final String CANCELADO = "Cancelado";

    public static final ZoneId LIMA = ZoneId.of("America/Lima");

    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final PlatoRepository platoRepository;
    private final ModoPagoRepository modoPagoRepository;

    public PedidoServicio(PedidoRepository pedidoRepository, DetallePedidoRepository detallePedidoRepository,
            PlatoRepository platoRepository, ModoPagoRepository modoPagoRepository) {
        this.pedidoRepository = pedidoRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.platoRepository = platoRepository;
        this.modoPagoRepository = modoPagoRepository;
    }

    public static boolean estaCerrado(Pedido p) {
        return ENTREGADO.equals(p.getEstado()) || CANCELADO.equals(p.getEstado());
    }

    // ------------------------------------------------------------------
    // CLIENTE: confirmar el pedido que armo en el carrito
    // ------------------------------------------------------------------
    public Pedido confirmar(Integer idcliente, Map<Integer, Integer> carrito, String direccion, String telefono,
            String metodoPago) {
        return confirmar(idcliente, carrito, direccion, telefono, metodoPago, null);
    }

    // "ubicacion" es el punto elegido en el mapa ("latitud,longitud"); puede venir
    // vacio
    @Transactional
    public Pedido confirmar(Integer idcliente, Map<Integer, Integer> carrito, String direccion, String telefono,
            String metodoPago, String ubicacion) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalArgumentException("Tu carrito está vacío. Agrega platos desde la carta.");
        }
        String dir = direccion == null ? "" : direccion.trim();
        String tel = telefono == null ? "" : telefono.trim();
        String pago = metodoPago == null ? "" : metodoPago.trim();

        if (dir.length() < 5 || dir.length() > 200) {
            throw new IllegalArgumentException("Escribe la dirección de entrega (entre 5 y 200 caracteres).");
        }
        if (!tel.matches("[0-9 +\\-]{7,20}")) {
            throw new IllegalArgumentException("Escribe un teléfono válido, por ejemplo 987 654 321.");
        }
        boolean pagoValido = false;
        for (ModoPago m : modoPagoRepository.findAll()) {
            if (m.getNombre().equals(pago)) {
                pagoValido = true;
            }
        }
        if (!pagoValido) {
            throw new IllegalArgumentException("Elige un modo de pago de la lista.");
        }

        // se revisa cada plato contra MySQL (existe, esta disponible) y se toma SU
        // precio de la base
        Pedido pedido = new Pedido();
        pedido.setIdcliente(idcliente);
        pedido.setFechaPedido(LocalDateTime.now(LIMA));
        pedido.setEstado(RECIBIDO);
        pedido.setDireccionEntrega(dir);
        pedido.setTelefono(tel);
        pedido.setUbicacion(normalizarUbicacion(ubicacion));
        pedido.setMetodoPago(pago);
        pedido.setTiempoEstimado("35-45 min");
        pedido.setTotal(BigDecimal.ZERO);

        Map<Integer, Plato> platos = new LinkedHashMap<>();
        for (Map.Entry<Integer, Integer> e : carrito.entrySet()) {
            Plato plato = platoRepository.findById(e.getKey()).orElse(null);
            if (plato == null || !Boolean.TRUE.equals(plato.getDisponible())) {
                throw new IllegalArgumentException("Un plato de tu carrito ya no está disponible. Revisa tu pedido.");
            }
            if (e.getValue() == null || e.getValue() < 1 || e.getValue() > CarritoServicio.MAXIMO_POR_PLATO) {
                throw new IllegalArgumentException("Revisa las cantidades de tu carrito.");
            }
            platos.put(e.getKey(), plato);
        }

        pedido = pedidoRepository.save(pedido);
        BigDecimal total = BigDecimal.ZERO;
        for (Map.Entry<Integer, Plato> e : platos.entrySet()) {
            int cantidad = carrito.get(e.getKey());
            DetallePedido d = nuevaLinea(pedido.getIdpedido(), e.getValue(), cantidad);
            detallePedidoRepository.save(d);
            total = total.add(d.getSubtotal());
        }
        pedido.setTotal(total);
        return pedidoRepository.save(pedido);
    }

    // ------------------------------------------------------------------
    // ADMINISTRADOR: agregar VARIOS platos a un pedido en una sola operacion
    // ------------------------------------------------------------------
    @Transactional
    public int agregarPlatos(Integer idpedido, List<Integer> idplatos, List<Integer> cantidades) {
        Pedido pedido = (idpedido == null) ? null : pedidoRepository.findById(idpedido).orElse(null);
        if (pedido == null) {
            throw new IllegalArgumentException("Elige el pedido al que quieres agregar los platos.");
        }
        if (estaCerrado(pedido)) {
            throw new IllegalArgumentException(
                    "El pedido ya está " + pedido.getEstado() + ", ya no se puede modificar.");
        }
        if (idplatos == null || cantidades == null || idplatos.size() != cantidades.size()) {
            throw new IllegalArgumentException("Revisa los platos y las cantidades que escribiste.");
        }

        // si el mismo plato se eligio dos veces en el formulario, se suman las
        // cantidades
        Map<Integer, Integer> solicitados = new LinkedHashMap<>();
        for (int i = 0; i < idplatos.size(); i++) {
            Integer idplato = idplatos.get(i);
            Integer cantidad = cantidades.get(i);
            if (idplato == null && cantidad == null) {
                continue; // fila vacia
            }
            if (idplato == null) {
                throw new IllegalArgumentException("Hay una fila con cantidad pero sin plato.");
            }
            if (cantidad == null || cantidad < 1 || cantidad > 99) {
                throw new IllegalArgumentException("Cada cantidad debe estar entre 1 y 99.");
            }
            solicitados.merge(idplato, cantidad, Integer::sum);
        }
        if (solicitados.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un plato.");
        }

        List<DetallePedido> existentes = detallePedidoRepository.findByIdpedido(idpedido);
        for (Map.Entry<Integer, Integer> e : solicitados.entrySet()) {
            Plato plato = platoRepository.findById(e.getKey()).orElse(null);
            if (plato == null) {
                throw new IllegalArgumentException("Uno de los platos elegidos no existe.");
            }
            DetallePedido linea = null;
            for (DetallePedido d : existentes) {
                if (d.getIdplato().equals(e.getKey())) {
                    linea = d;
                }
            }
            if (linea == null) {
                detallePedidoRepository.save(nuevaLinea(idpedido, plato, e.getValue()));
            } else {
                // el plato ya estaba en el pedido: se suma a la misma linea
                linea.setCantidad(linea.getCantidad() + e.getValue());
                linea.setSubtotal(linea.getPrecioUnitario().multiply(BigDecimal.valueOf(linea.getCantidad())));
                detallePedidoRepository.save(linea);
            }
        }
        recalcularTotal(idpedido);
        return solicitados.size();
    }

    // vuelve a sumar los subtotales del detalle y deja el total correcto en la
    // tabla pedidos
    @Transactional
    public BigDecimal recalcularTotal(Integer idpedido) {
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido d : detallePedidoRepository.findByIdpedido(idpedido)) {
            total = total.add(d.getSubtotal());
        }
        Pedido pedido = pedidoRepository.findById(idpedido).orElse(null);
        if (pedido != null) {
            pedido.setTotal(total);
            pedidoRepository.save(pedido);
        }
        return total;
    }

    // ------------------------------------------------------------------
    // ADMINISTRADOR: avanzar el estado, entregar (y generar boleta) o cancelar
    // ------------------------------------------------------------------
    @Transactional
    public Pedido cambiarEstado(Integer idpedido, String nuevoEstado) {
        Pedido pedido = buscar(idpedido);
        if (estaCerrado(pedido)) {
            throw new IllegalArgumentException("El pedido ya está " + pedido.getEstado() + ".");
        }
        if (!PREPARANDO.equals(nuevoEstado) && !EN_CAMINO.equals(nuevoEstado)) {
            throw new IllegalArgumentException("Estado no permitido.");
        }
        pedido.setEstado(nuevoEstado);
        return pedidoRepository.save(pedido);
    }

    // marca el pedido como ENTREGADO y guarda la fecha y hora de la entrega (con
    // eso se emite la boleta)
    @Transactional
    public Pedido entregar(Integer idpedido) {
        Pedido pedido = buscar(idpedido);
        if (ENTREGADO.equals(pedido.getEstado())) {
            return pedido; // ya estaba entregado: la boleta ya existe
        }
        if (CANCELADO.equals(pedido.getEstado())) {
            throw new IllegalArgumentException("Un pedido cancelado no se puede entregar.");
        }
        if (detallePedidoRepository.findByIdpedido(idpedido).isEmpty()) {
            throw new IllegalArgumentException(
                    "Este pedido todavía no tiene platos. Agrégalos en el detalle antes de entregarlo.");
        }
        recalcularTotal(idpedido);
        pedido = buscar(idpedido);
        pedido.setEstado(ENTREGADO);
        pedido.setFechaEntrega(LocalDateTime.now(LIMA));
        return pedidoRepository.save(pedido);
    }

    // ------------------------------------------------------------------
    // CLIENTE: cambiar direccion / telefono / punto del mapa mientras el pedido aun
    // no sale
    // ------------------------------------------------------------------
    @Transactional
    public Pedido actualizarEntrega(Integer idpedido, Integer idcliente, String direccion, String telefono,
            String ubicacion) {
        Pedido pedido = buscar(idpedido);
        if (idcliente == null || !idcliente.equals(pedido.getIdcliente())) {
            throw new IllegalArgumentException("Ese pedido no es tuyo.");
        }
        if (!RECIBIDO.equals(pedido.getEstado()) && !PREPARANDO.equals(pedido.getEstado())) {
            throw new IllegalArgumentException(
                    "Ya no puedes cambiar la dirección porque el pedido salió o se cerró. Comunícate con el restaurante.");
        }
        String dir = direccion == null ? "" : direccion.trim();
        String tel = telefono == null ? "" : telefono.trim();
        if (dir.length() < 5 || dir.length() > 200) {
            throw new IllegalArgumentException("Escribe la dirección de entrega (entre 5 y 200 caracteres).");
        }
        if (!tel.matches("[0-9 +\\-]{7,20}")) {
            throw new IllegalArgumentException("Escribe un teléfono válido, por ejemplo 987 654 321.");
        }
        pedido.setDireccionEntrega(dir);
        pedido.setTelefono(tel);
        pedido.setUbicacion(normalizarUbicacion(ubicacion));
        return pedidoRepository.save(pedido);
    }

    // acepta "lat,lng" y lo devuelve limpio (6 decimales); vacio -> null; algo raro
    // -> error
    public static String normalizarUbicacion(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String[] partes = texto.trim().split(",");
        if (partes.length != 2) {
            throw new IllegalArgumentException("La ubicación del mapa no es válida. Vuelve a marcarla.");
        }
        try {
            double lat = Double.parseDouble(partes[0].trim());
            double lng = Double.parseDouble(partes[1].trim());
            if (lat < -90 || lat > 90 || lng < -180 || lng > 180) {
                throw new NumberFormatException();
            }
            return String.format(java.util.Locale.US, "%.6f,%.6f", lat, lng);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("La ubicación del mapa no es válida. Vuelve a marcarla.");
        }
    }

    // idclienteSolicitante == null significa que cancela el administrador
    @Transactional
    public Pedido cancelar(Integer idpedido, Integer idclienteSolicitante) {
        Pedido pedido = buscar(idpedido);
        if (idclienteSolicitante != null) {
            if (!idclienteSolicitante.equals(pedido.getIdcliente())) {
                throw new IllegalArgumentException("Ese pedido no es tuyo.");
            }
            if (!RECIBIDO.equals(pedido.getEstado())) {
                throw new IllegalArgumentException(
                        "Solo puedes cancelar mientras el pedido está en estado Recibido. Comunícate con el restaurante.");
            }
        } else if (estaCerrado(pedido)) {
            throw new IllegalArgumentException("El pedido ya está " + pedido.getEstado() + ".");
        }
        pedido.setEstado(CANCELADO);
        return pedidoRepository.save(pedido);
    }

    // el detalle del pedido con el nombre de cada plato (para mostrarlo en
    // pantalla)
    public List<LineaPedido> lineas(Integer idpedido) {
        List<LineaPedido> salida = new java.util.ArrayList<>();
        for (DetallePedido d : detallePedidoRepository.findByIdpedido(idpedido)) {
            String nombre = platoRepository.findById(d.getIdplato()).map(p -> p.getNombre())
                    .orElse("Plato #" + d.getIdplato());
            salida.add(new LineaPedido(d.getIddetalle(), d.getIdplato(), nombre, d.getCantidad(), d.getPrecioUnitario(),
                    d.getSubtotal()));
        }
        return salida;
    }

    // ------------------------------------------------------------------
    private Pedido buscar(Integer idpedido) {
        Pedido pedido = (idpedido == null) ? null : pedidoRepository.findById(idpedido).orElse(null);
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no existe.");
        }
        return pedido;
    }

    private DetallePedido nuevaLinea(Integer idpedido, Plato plato, int cantidad) {
        DetallePedido d = new DetallePedido();
        d.setIdpedido(idpedido);
        d.setIdplato(plato.getIdplato());
        d.setCantidad(cantidad);
        d.setPrecioUnitario(plato.getPrecio());
        d.setSubtotal(plato.getPrecio().multiply(BigDecimal.valueOf(cantidad)));
        return d;
    }
}
