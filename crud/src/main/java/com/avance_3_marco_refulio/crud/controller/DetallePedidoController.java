package com.avance_3_marco_refulio.crud.controller;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.avance_3_marco_refulio.crud.model.DetallePedido;
import com.avance_3_marco_refulio.crud.model.Pedido;
import com.avance_3_marco_refulio.crud.model.Plato;
import com.avance_3_marco_refulio.crud.repository.DetallePedidoRepository;
import com.avance_3_marco_refulio.crud.repository.PedidoRepository;
import com.avance_3_marco_refulio.crud.repository.PlatoRepository;

@Controller
@RequestMapping("/detalles")
public class DetallePedidoController {

    private final DetallePedidoRepository detallePedidoRepository;
    private final PedidoRepository pedidoRepository;
    private final PlatoRepository platoRepository;

    public DetallePedidoController(DetallePedidoRepository detallePedidoRepository, PedidoRepository pedidoRepository, PlatoRepository platoRepository) {
        this.detallePedidoRepository = detallePedidoRepository;
        this.pedidoRepository = pedidoRepository;
        this.platoRepository = platoRepository;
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

    // ---- calculos del detalle
    private void calcularSubtotal(DetallePedido detalle) {
        BigDecimal precio = detalle.getPrecioUnitario();
        if (precio == null) {
            Plato plato = platoRepository.findById(detalle.getIdplato()).orElse(null);
            precio = (plato != null) ? plato.getPrecio() : BigDecimal.ZERO;
            detalle.setPrecioUnitario(precio);
        }
        detalle.setSubtotal(precio.multiply(BigDecimal.valueOf(detalle.getCantidad().longValue())));
    }

    private void recalcularTotal(Integer idpedido) {
        if (idpedido == null) {
            return;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido d : detallePedidoRepository.findByIdpedido(idpedido)) {
            total = total.add(d.getSubtotal());
        }
        Pedido pedido = pedidoRepository.findById(idpedido).orElse(null);
        if (pedido != null) {
            pedido.setTotal(total);
            pedidoRepository.save(pedido);
        }
    }

    @GetMapping
    public String listarDetalles(Model model) {
        model.addAttribute("detallesL", detallePedidoRepository.findAll());
        cargarCombos(model);
        return "detalles/listar";
    }

    // creacion de registros de detalles
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("detallesc", new DetallePedido());
        cargarCombos(model);
        return "detalles/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearDetallePedido(@ModelAttribute("detalle") DetallePedido detalle, RedirectAttributes ra) {
        try {
            calcularSubtotal(detalle);
            detallePedidoRepository.save(detalle);
            recalcularTotal(detalle.getIdpedido());
            ra.addFlashAttribute("mensaje", "Detalle agregado y total del pedido actualizado.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar el detalle, revisa los datos ingresados.");
        }
        return "redirect:/detalles";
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
            detalle.setIddetalle(id);
            calcularSubtotal(detalle);
            detallePedidoRepository.save(detalle);
            recalcularTotal(detalle.getIdpedido());
            if (pedidoAnterior != null && !pedidoAnterior.equals(detalle.getIdpedido())) {
                recalcularTotal(pedidoAnterior);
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
        detallePedidoRepository.deleteById(id);
        recalcularTotal(idpedido);
        ra.addFlashAttribute("mensaje", "Detalle eliminado y total del pedido actualizado.");
        return "redirect:/detalles";
    }
}
