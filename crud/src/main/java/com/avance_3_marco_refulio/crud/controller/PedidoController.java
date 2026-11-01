package com.avance_3_marco_refulio.crud.controller;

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

import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.model.Pedido;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.PedidoRepository;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;

    public PedidoController(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
    }

    // ---- listas desplegables (id -> texto que se muestra)
    private Map<Integer, String> mapaClientes() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Cliente c : clienteRepository.findAll()) {
            mapa.put(c.getIdcliente(), c.getNombres() + " " + c.getApellidos());
        }
        return mapa;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("clientesMap", mapaClientes());
    }

    @GetMapping
    public String listarPedidos(Model model) {
        model.addAttribute("pedidosL", pedidoRepository.findAll());
        cargarCombos(model);
        return "pedidos/listar";
    }

    // creacion de registros de pedidos
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("pedidosc", new Pedido());
        cargarCombos(model);
        return "pedidos/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearPedido(@ModelAttribute("pedido") Pedido pedido, RedirectAttributes ra) {
        try {
            pedidoRepository.save(pedido);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/pedidos";
    }

    // edicion de registros de pedidos
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("pedidosE", pedidoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idpedido: " + id)));
        cargarCombos(model);
        return "pedidos/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarPedido(@PathVariable("id") Integer id, @ModelAttribute("pedido") Pedido pedido, RedirectAttributes ra) {
        try {
            pedido.setIdpedido(id);
            pedidoRepository.save(pedido);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/pedidos";
    }

    // eliminacion de registros de pedidos
    @GetMapping("/eliminar/{id}")
    public String eliminarPedido(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            pedidoRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/pedidos";
    }
}
