package com.marco.proyecto_final.controller;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriUtils;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.marco.proyecto_final.config.SesionUtil;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.service.PedidoServicio;

import jakarta.servlet.http.HttpSession;

// "Mi pedido": el cliente ve SUS pedidos guardados en MySQL y sigue el estado de cada uno
@Controller
@RequestMapping("/cliente/pedidos")
public class ClientePedidosController {

    // los 4 pasos del seguimiento, en orden
    public static final List<String> PASOS = List.of(
            PedidoServicio.RECIBIDO, PedidoServicio.PREPARANDO, PedidoServicio.EN_CAMINO, PedidoServicio.ENTREGADO);

    private final PedidoRepository pedidoRepository;
    private final PedidoServicio pedidoServicio;

    public ClientePedidosController(PedidoRepository pedidoRepository, PedidoServicio pedidoServicio) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoServicio = pedidoServicio;
    }

    @GetMapping
    public String misPedidos(HttpSession sesion, Model model) {
        model.addAttribute("pedidosL",
                pedidoRepository.findByIdclienteOrderByIdpedidoDesc(SesionUtil.idCliente(sesion)));
        return "cliente/pedidos";
    }

    @GetMapping("/{id}")
    public String seguimiento(@PathVariable("id") Integer id, HttpSession sesion, Model model, RedirectAttributes ra) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        if (pedido == null || !pedido.getIdcliente().equals(SesionUtil.idCliente(sesion))) {
            ra.addFlashAttribute("error", "No encontramos ese pedido en tu cuenta.");
            return "redirect:/cliente/pedidos";
        }
        // cuantos pasos del seguimiento ya se cumplieron (0 si el pedido fue cancelado)
        int indice = PASOS.indexOf(pedido.getEstado());
        List<String> pasos = new ArrayList<>(PASOS);
        List<String> clases = new ArrayList<>();
        for (int i = 0; i < pasos.size(); i++) {
            if (indice < 0) {
                clases.add("");
            } else if (i < indice || (i == indice && PedidoServicio.ENTREGADO.equals(pedido.getEstado()))) {
                clases.add("done");
            } else if (i == indice) {
                clases.add("active");
            } else {
                clases.add("");
            }
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("pasos", pasos);
        model.addAttribute("clasesPasos", clases);
        model.addAttribute("lineas", pedidoServicio.lineas(id));
        model.addAttribute("cancelado", PedidoServicio.CANCELADO.equals(pedido.getEstado()));
        model.addAttribute("entregado", PedidoServicio.ENTREGADO.equals(pedido.getEstado()));
        model.addAttribute("puedeCancelar", PedidoServicio.RECIBIDO.equals(pedido.getEstado()));
        model.addAttribute("puedeEditarEntrega", PedidoServicio.RECIBIDO.equals(pedido.getEstado())
                || PedidoServicio.PREPARANDO.equals(pedido.getEstado()));
                
        // mapa: si el cliente marco un punto se usa ese, si no se busca por la
        // direccion escrita
        String consulta = (pedido.getUbicacion() != null && !pedido.getUbicacion().isBlank())
                ? pedido.getUbicacion()
                : pedido.getDireccionEntrega() + ", Lima, Perú";
        String q = UriUtils.encode(consulta, StandardCharsets.UTF_8);
        model.addAttribute("mapaSrc", "https://maps.google.com/maps?q=" + q + "&z=17&output=embed");
        model.addAttribute("mapaLink", "https://www.google.com/maps/search/?api=1&query=" + q);
        model.addAttribute("whatsappLink", "https://wa.me/51997912254?text="
                + UriUtils.encode("Hola, quiero consultar por mi pedido #" + pedido.getNumero(),
                        StandardCharsets.UTF_8));
        return "cliente/pedido";
    }

    // el cliente corrige direccion, telefono o el punto del mapa mientras el pedido
    // aun no sale
    @PostMapping("/{id}/entrega")
    public String cambiarEntrega(@PathVariable("id") Integer id,
            @RequestParam("direccion") String direccion, @RequestParam("telefono") String telefono,
            @RequestParam(value = "ubicacion", required = false) String ubicacion,
            HttpSession sesion, RedirectAttributes ra) {
        try {
            pedidoServicio.actualizarEntrega(id, SesionUtil.idCliente(sesion), direccion, telefono, ubicacion);
            ra.addFlashAttribute("mensaje", "Listo, actualizamos la dirección y el punto de entrega de tu pedido.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cliente/pedidos/" + id;
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable("id") Integer id, HttpSession sesion, RedirectAttributes ra) {
        try {
            pedidoServicio.cancelar(id, SesionUtil.idCliente(sesion));
            ra.addFlashAttribute("mensaje", "Tu pedido fue cancelado.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cliente/pedidos/" + id;
    }
}
