package com.marco.proyecto_final.controller;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.marco.proyecto_final.model.DetallePedido;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.model.Plato;
import com.marco.proyecto_final.repository.DetallePedidoRepository;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.repository.PlatoRepository;
import com.marco.proyecto_final.service.PedidoServicio;

@Controller
@RequestMapping("/detalles")
public class DetallePedidoController {

    private final DetallePedidoRepository detallePedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final PlatoRepository platoRepository;
    private final PedidoServicio pedidoServicio;

    public DetallePedidoController(DetallePedidoRepository detallePedidoRepository, PedidoRepository pedidoRepository,
                                   PlatoRepository platoRepository, PedidoServicio pedidoServicio) {
        this.detallePedidoRepository = detallePedidoRepository;
        this.pedidoRepository = pedidoRepository;
        this.platoRepository = platoRepository;
        this.pedidoServicio = pedidoServicio;
    }

    // ---- listas desplegables (id -> texto que se muestra)
    private Map<Integer, String> mapaPedidos() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Pedido p : pedidoRepository.findAll()) {
            mapa.put(p.getIdpedido(), "Pedido #" + String.format("%05d", p.getIdpedido()));
        }
        return mapa;
    }

    private Map<Integer, String> mapaPlatos() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Plato p : platoRepository.findAll()) {
            mapa.put(p.getIdplato(), p.getNombre() + " - S/ " + p.getPrecio());
        }
        return mapa;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("pedidosMap", mapaPedidos());
        model.addAttribute("platosMap", mapaPlatos());
    }

    // ---- calculos del detalle (solo para EDITAR una linea suelta)
    private void calcularSubtotal(DetallePedido detalle) {
        BigDecimal precio = detalle.getPrecioUnitario();
        if (precio == null) {
            Plato plato = platoRepository.findById(detalle.getIdplato()).orElse(null);
            precio = (plato != null) ? plato.getPrecio() : BigDecimal.ZERO;
            detalle.setPrecioUnitario(precio);
        }
        detalle.setSubtotal(precio.multiply(BigDecimal.valueOf(detalle.getCantidad().longValue())));
    }

    private boolean pedidoCerrado(Integer idpedido) {
        Pedido p = (idpedido == null) ? null : pedidoRepository.findById(idpedido).orElse(null);
        return p != null && PedidoServicio.estaCerrado(p);
    }

    @GetMapping
    public String listarDetalles(Model model) {
        List<DetallePedido> detalles = new java.util.ArrayList<>(detallePedidoRepository.findAll());
        detalles.sort((a, b) -> a.getIdpedido().compareTo(b.getIdpedido()) != 0
                ? a.getIdpedido().compareTo(b.getIdpedido()) : a.getIddetalle().compareTo(b.getIddetalle()));
        // total de cada pedido, para mostrarlo junto a sus platos
        Map<Integer, BigDecimal> totales = new LinkedHashMap<>();
        for (Pedido p : pedidoRepository.findAll()) {
            totales.put(p.getIdpedido(), p.getTotal());
        }
        model.addAttribute("detallesL", detalles);
        model.addAttribute("totalesMap", totales);
        cargarCombos(model);
        return "detalles/listar";
    }

    // formulario para registrar VARIOS platos de un pedido de una sola vez
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(@RequestParam(value = "idpedido", required = false) Integer idpedido, Model model) {
        model.addAttribute("idpedidoSel", idpedido);
        model.addAttribute("platosL", platoRepository.findAll());
        model.addAttribute("pedidosMap", mapaPedidos());
        return "detalles/crear";
    }

    // recibe TODAS las filas del formulario (varios platos y sus cantidades) y las guarda juntas
    @PostMapping
    public String crearDetalles(@RequestParam(value = "idpedido", required = false) Integer idpedido,
                                @RequestParam(value = "idplato", required = false) List<Integer> idplatos,
                                @RequestParam(value = "cantidad", required = false) List<Integer> cantidades,
                                RedirectAttributes ra) {
        try {
            int lineas = pedidoServicio.agregarPlatos(idpedido, idplatos, cantidades);
            ra.addFlashAttribute("mensaje", lineas + (lineas == 1 ? " plato agregado" : " platos agregados")
                    + " al pedido y total actualizado.");
            return "redirect:/pedidos/ver/" + idpedido;
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/detalles/nuevo" + (idpedido != null ? "?idpedido=" + idpedido : "");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar el detalle, revisa los datos ingresados.");
            return "redirect:/detalles/nuevo" + (idpedido != null ? "?idpedido=" + idpedido : "");
        }
    }

    // edicion de registros de detalles
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("detallesE", detallePedidoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido iddetalle: " + id)));
        cargarCombos(model);
        return "detalles/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarDetallePedido(@PathVariable("id") Integer id, @ModelAttribute("detalle") DetallePedido detalle, RedirectAttributes ra) {
        try {
            Integer pedidoAnterior = detallePedidoRepository.findById(id).map(DetallePedido::getIdpedido).orElse(null);
            if (pedidoCerrado(pedidoAnterior) || pedidoCerrado(detalle.getIdpedido())) {
                ra.addFlashAttribute("error", "El pedido ya está cerrado (Entregado o Cancelado), ya no se puede modificar.");
                return "redirect:/detalles";
            }
            detalle.setIddetalle(id);
            calcularSubtotal(detalle);
            detallePedidoRepository.save(detalle);
            pedidoServicio.recalcularTotal(detalle.getIdpedido());
            if (pedidoAnterior != null && !pedidoAnterior.equals(detalle.getIdpedido())) {
                pedidoServicio.recalcularTotal(pedidoAnterior);
            }
            ra.addFlashAttribute("mensaje", "Detalle actualizado y total del pedido recalculado.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar el detalle, revisa los datos ingresados.");
        }
        return "redirect:/detalles";
    }

    // eliminacion de registros de detalles
    @GetMapping("/eliminar/{id}")
    public String eliminarDetallePedido(@PathVariable("id") Integer id, RedirectAttributes ra) {
        Integer idpedido = detallePedidoRepository.findById(id).map(DetallePedido::getIdpedido).orElse(null);
        if (pedidoCerrado(idpedido)) {
            ra.addFlashAttribute("error", "El pedido ya está cerrado (Entregado o Cancelado), ya no se puede modificar.");
            return "redirect:/detalles";
        }
        detallePedidoRepository.deleteById(id);
        if (idpedido != null) {
            pedidoServicio.recalcularTotal(idpedido);
        }
        ra.addFlashAttribute("mensaje", "Detalle eliminado y total del pedido actualizado.");
        return "redirect:/detalles";
    }
}
