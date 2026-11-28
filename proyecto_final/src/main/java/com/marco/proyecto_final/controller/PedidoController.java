package com.marco.proyecto_final.controller;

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

import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.PedidoRepository;
import com.marco.proyecto_final.service.PedidoServicio;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/pedidos")
public class PedidoController {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final PedidoServicio pedidoServicio;

    public PedidoController(PedidoRepository pedidoRepository, ClienteRepository clienteRepository,
                            PedidoServicio pedidoServicio) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.pedidoServicio = pedidoServicio;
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
            ajustarFechaEntrega(pedido, null);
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
            ajustarFechaEntrega(pedido, pedidoRepository.findById(id).orElse(null));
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

    // la fecha de entrega acompana al estado: se guarda al pasar a Entregado y se limpia si deja de serlo
    private void ajustarFechaEntrega(Pedido nuevo, Pedido anterior) {
        if (PedidoServicio.ENTREGADO.equals(nuevo.getEstado())) {
            if (anterior != null && anterior.getFechaEntrega() != null) {
                nuevo.setFechaEntrega(anterior.getFechaEntrega());
            } else {
                nuevo.setFechaEntrega(java.time.LocalDateTime.now(PedidoServicio.LIMA));
            }
        } else {
            nuevo.setFechaEntrega(null);
        }
    }

    // ---- ficha del pedido: datos, platos y total, con los botones para entregarlo y generar la boleta
    @GetMapping("/ver/{id}")
    public String verPedido(@PathVariable("id") Integer id, Model model, RedirectAttributes ra) {
        Pedido pedido = pedidoRepository.findById(id).orElse(null);
        if (pedido == null) {
            ra.addFlashAttribute("error", "El pedido no existe.");
            return "redirect:/pedidos";
        }
        model.addAttribute("pedido", pedido);
        model.addAttribute("cliente", clienteRepository.findById(pedido.getIdcliente()).orElse(null));
        model.addAttribute("lineas", pedidoServicio.lineas(id));
        model.addAttribute("cerrado", PedidoServicio.estaCerrado(pedido));
        model.addAttribute("entregado", PedidoServicio.ENTREGADO.equals(pedido.getEstado()));
        return "pedidos/ver";
    }

    // el administrador avanza el estado: Preparando / En camino (el cliente lo ve en su seguimiento)
    @PostMapping("/estado/{id}")
    public String cambiarEstado(@PathVariable("id") Integer id, @RequestParam("estado") String estado, RedirectAttributes ra) {
        try {
            pedidoServicio.cambiarEstado(id, estado);
            ra.addFlashAttribute("mensaje", "El pedido ahora está: " + estado + ".");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/ver/" + id;
    }

    // marca el pedido como ENTREGADO y abre la boleta lista para imprimir en PDF
    @PostMapping("/entregar/{id}")
    public String entregar(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            pedidoServicio.entregar(id);
            ra.addFlashAttribute("mensaje", "Pedido ENTREGADO. Aquí está la boleta, ya puedes imprimirla en PDF.");
            return "redirect:/boleta/" + id;
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/pedidos/ver/" + id;
        }
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            pedidoServicio.cancelar(id, null);
            ra.addFlashAttribute("mensaje", "El pedido fue cancelado.");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/pedidos/ver/" + id;
    }
}
