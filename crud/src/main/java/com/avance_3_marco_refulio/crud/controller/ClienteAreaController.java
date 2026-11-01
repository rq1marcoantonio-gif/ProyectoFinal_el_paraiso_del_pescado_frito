package com.avance_3_marco_refulio.crud.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.ModoPagoRepository;
import com.avance_3_marco_refulio.crud.repository.PedidoRepository;
import com.avance_3_marco_refulio.crud.repository.ReservaRepository;
import com.avance_3_marco_refulio.crud.repository.ZonaRepository;

import jakarta.servlet.http.HttpServletRequest;

// Ambiente del cliente: solo ve SUS datos, SUS pedidos y SUS reservas
@Controller
@RequestMapping("/cliente")
public class ClienteAreaController {

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final PedidoRepository pedidoRepository;
    private final ReservaRepository reservaRepository;

    public ClienteAreaController(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
                                 ModoPagoRepository modoPagoRepository, PedidoRepository pedidoRepository,
                                 ReservaRepository reservaRepository) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.pedidoRepository = pedidoRepository;
        this.reservaRepository = reservaRepository;
    }

    // "latido": la pagina del cliente lo llama cada rato para seguir marcado en linea
    @GetMapping("/ping")
    @ResponseBody
    public String ping() {
        return "ok";
    }

    @GetMapping
    public String panel(HttpServletRequest request, Model model) {
        Integer id = (Integer) request.getSession().getAttribute("sesionId");
        Cliente cliente = clienteRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        model.addAttribute("cliente", cliente);
        model.addAttribute("zonaNombre", zonaRepository.findById(cliente.getIdzona()).map(z -> z.getNombre()).orElse("-"));
        model.addAttribute("modoNombre", modoPagoRepository.findById(cliente.getIdmodo()).map(m -> m.getNombre()).orElse("-"));
        model.addAttribute("pedidosL", pedidoRepository.findByIdclienteOrderByIdpedidoDesc(id));
        model.addAttribute("reservasL", reservaRepository.findByIdclienteOrderByFechaDesc(id));
        return "cliente/panel";
    }
}
