package com.marco.proyecto_final.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.marco.proyecto_final.config.SesionUtil;
import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.Mesa;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.model.Reserva;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.MesaRepository;
import com.marco.proyecto_final.repository.ModoPagoRepository;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.repository.ReservaRepository;
import com.marco.proyecto_final.repository.ZonaRepository;
import com.marco.proyecto_final.service.PedidoServicio;
import com.marco.proyecto_final.service.ReservaServicio;

import jakarta.servlet.http.HttpSession;

// Ambiente del cliente: solo ve SUS datos, SUS pedidos y SUS reservas (todo leido de MySQL)
@Controller
@RequestMapping("/cliente")
public class ClienteAreaController {

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final PedidoRepository pedidoRepository;
    private final ReservaRepository reservaRepository;
    private final MesaRepository mesaRepository;

    public ClienteAreaController(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
                                 ModoPagoRepository modoPagoRepository, PedidoRepository pedidoRepository,
                                 ReservaRepository reservaRepository, MesaRepository mesaRepository) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.pedidoRepository = pedidoRepository;
        this.reservaRepository = reservaRepository;
        this.mesaRepository = mesaRepository;
    }

    // "latido": la pagina del cliente lo llama cada rato para seguir marcado en linea
    @GetMapping("/ping")
    @ResponseBody
    public String ping() {
        return "ok";
    }

    @GetMapping
    public String panel(HttpSession sesion, Model model) {
        Integer id = SesionUtil.idCliente(sesion);
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        model.addAttribute("cliente", cliente);
        model.addAttribute("zonaNombre", zonaRepository.findById(cliente.getIdzona()).map(z -> z.getNombre()).orElse("-"));
        model.addAttribute("modoNombre", modoPagoRepository.findById(cliente.getIdmodo()).map(m -> m.getNombre()).orElse("-"));

        java.util.List<Pedido> pedidos = pedidoRepository.findByIdclienteOrderByIdpedidoDesc(id);
        java.util.List<Reserva> reservas = reservaRepository.findByIdclienteOrderByFechaDescHoraDesc(id);
        model.addAttribute("pedidosL", pedidos);
        model.addAttribute("reservasL", reservas);

        // resumen de su actividad
        Pedido enCurso = null;
        int entregados = 0;
        for (Pedido p : pedidos) {
            if (enCurso == null && !PedidoServicio.estaCerrado(p)) {
                enCurso = p;
            }
            if (PedidoServicio.ENTREGADO.equals(p.getEstado())) {
                entregados++;
            }
        }
        int proximas = 0;
        java.time.LocalDate hoy = ReservaServicio.hoy();
        for (Reserva r : reservas) {
            if (!ReservaServicio.CANCELADA.equals(r.getEstado()) && !r.getFecha().isBefore(hoy)) {
                proximas++;
            }
        }
        model.addAttribute("pedidoEnCurso", enCurso);
        model.addAttribute("totalPedidos", pedidos.size());
        model.addAttribute("pedidosEntregados", entregados);
        model.addAttribute("reservasProximas", proximas);

        Map<Integer, Integer> numeroMesa = new LinkedHashMap<>();
        for (Mesa m : mesaRepository.findAll()) {
            numeroMesa.put(m.getIdmesa(), m.getNumero());
        }
        model.addAttribute("numeroMesa", numeroMesa);
        model.addAttribute("hoy", hoy);
        return "cliente/panel";
    }
}
