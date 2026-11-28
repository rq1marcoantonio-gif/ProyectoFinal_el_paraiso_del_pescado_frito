package com.marco.proyecto_final.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.DetallePedido;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.DetallePedidoRepository;
import com.marco.proyecto_final.repository.PlatoRepository;
import com.marco.proyecto_final.repository.ZonaRepository;

// Arma los datos de la boleta leyendo MySQL (pedido, cliente, zona y platos) y los deja listos para
// mostrarlos en pantalla o convertirlos a PDF.
@Service
public class BoletaServicio {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    // el IGV del Peru es 18% y ya viene incluido en los precios de la carta
    private static final BigDecimal IGV = new BigDecimal("0.18");

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final PlatoRepository platoRepository;

    public BoletaServicio(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
            DetallePedidoRepository detallePedidoRepository, PlatoRepository platoRepository) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.detallePedidoRepository = detallePedidoRepository;
        this.platoRepository = platoRepository;
    }

    public static String dinero(BigDecimal valor) {
        DecimalFormat df = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        return df.format(valor);
    }

    public static String numeroBoleta(Integer idpedido) {
        return "B001-" + String.format("%06d", idpedido);
    }

    public BoletaDatos armar(Pedido pedido) {
        if (!PedidoServicio.ENTREGADO.equals(pedido.getEstado())) {
            throw new IllegalArgumentException("La boleta se emite cuando el pedido está ENTREGADO.");
        }
        Cliente cliente = clienteRepository.findById(pedido.getIdcliente()).orElse(null);
        if (cliente == null) {
            throw new IllegalArgumentException("No se encontró al cliente de este pedido.");
        }

        BoletaDatos b = new BoletaDatos();
        b.setNumeroBoleta(numeroBoleta(pedido.getIdpedido()));
        b.setEstado("ENTREGADO");
        b.setIdpedido(pedido.getIdpedido());
        b.setNumeroPedido(String.format("%05d", pedido.getIdpedido()));
        b.setClienteNombre(cliente.getNombres() + " " + cliente.getApellidos());
        b.setDni(cliente.getDni());
        b.setTelefono(pedido.getTelefono());
        b.setCorreo(cliente.getCorreo());
        b.setDireccionEntrega(pedido.getDireccionEntrega());
        b.setZona(zonaRepository.findById(cliente.getIdzona()).map(z -> z.getNombre()).orElse("-"));
        b.setMetodoPago(pedido.getMetodoPago());
        b.setFechaPedido(pedido.getFechaPedido().format(FECHA_HORA));
        LocalDateTime entrega = pedido.getFechaEntrega() != null ? pedido.getFechaEntrega() : pedido.getFechaPedido();
        b.setFechaEntrega(entrega.format(FECHA_HORA));
        b.setEmitida(LocalDateTime.now(PedidoServicio.LIMA).format(FECHA_HORA));

        BigDecimal suma = BigDecimal.ZERO;
        int numero = 0;
        int platos = 0;
        for (DetallePedido d : detallePedidoRepository.findByIdpedido(pedido.getIdpedido())) {
            numero++;
            platos += d.getCantidad();
            suma = suma.add(d.getSubtotal());
            String nombre = platoRepository.findById(d.getIdplato()).map(p -> p.getNombre())
                    .orElse("Plato #" + d.getIdplato());
            b.getLineas().add(new BoletaDatos.Linea(numero, nombre, d.getCantidad(), dinero(d.getPrecioUnitario()),
                    dinero(d.getSubtotal())));
        }
        b.setCantidadPlatos(platos);
        // IGV incluido = total - total / 1.18
        BigDecimal igv = suma.subtract(suma.divide(BigDecimal.ONE.add(IGV), 2, RoundingMode.HALF_UP));
        b.setSubtotal(dinero(suma));
        b.setIgv(dinero(igv));
        b.setTotal(dinero(suma));
        return b;
    }
}
