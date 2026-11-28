package com.marco.proyecto_final.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.marco.proyecto_final.config.SesionUtil;
import com.marco.proyecto_final.model.Categoria;
import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.ModoPago;
import com.marco.proyecto_final.model.Pedido;
import com.marco.proyecto_final.model.Plato;
import com.marco.proyecto_final.repository.CategoriaRepository;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.ModoPagoRepository;
import com.marco.proyecto_final.repository.PlatoRepository;
import com.marco.proyecto_final.service.CarritoServicio;
import com.marco.proyecto_final.service.PedidoServicio;

import jakarta.servlet.http.HttpSession;

// La carta y el carrito del cliente. La carta se lee de MySQL (tablas categorias y platos) y el pedido
// confirmado se guarda en MySQL (tablas pedidos y detalle_pedidos).
@Controller
@RequestMapping("/cliente")
public class CartaController {

    // una categoria con sus platos, tal como se muestra en la carta
    public static class Grupo {
        private final Categoria categoria;
        private final List<Plato> platos = new ArrayList<>();

        public Grupo(Categoria categoria) {
            this.categoria = categoria;
        }

        public Categoria getCategoria() {
            return categoria;
        }

        public List<Plato> getPlatos() {
            return platos;
        }
    }

    private final CategoriaRepository categoriaRepository;
    private final PlatoRepository platoRepository;
    private final ClienteRepository clienteRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final CarritoServicio carritoServicio;
    private final PedidoServicio pedidoServicio;

    public CartaController(CategoriaRepository categoriaRepository, PlatoRepository platoRepository,
            ClienteRepository clienteRepository, ModoPagoRepository modoPagoRepository,
            CarritoServicio carritoServicio, PedidoServicio pedidoServicio) {
        this.categoriaRepository = categoriaRepository;
        this.platoRepository = platoRepository;
        this.clienteRepository = clienteRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.carritoServicio = carritoServicio;
        this.pedidoServicio = pedidoServicio;
    }

    // ---- la carta
    @GetMapping("/carta")
    public String carta(HttpSession sesion, Model model) {
        List<Plato> platos = platoRepository.findByDisponibleTrueOrderByIdcategoriaAscIdplatoAsc();
        List<Grupo> grupos = new ArrayList<>();
        for (Categoria c : categoriaRepository.findAll()) {
            Grupo g = new Grupo(c);
            for (Plato p : platos) {
                if (p.getIdcategoria().equals(c.getIdcategoria())) {
                    g.getPlatos().add(p);
                }
            }
            if (!g.getPlatos().isEmpty()) {
                grupos.add(g);
            }
        }
        model.addAttribute("grupos", grupos);
        model.addAttribute("enCarrito", carritoServicio.obtener(sesion));
        return "cliente/carta";
    }

    // ---- agregar un plato al carrito (desde la carta)
    @PostMapping("/carrito/agregar")
    public String agregar(@RequestParam("idplato") Integer idplato,
            @RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
            HttpSession sesion, RedirectAttributes ra) {
        try {
            String nombre = carritoServicio.agregar(sesion, idplato, cantidad == null ? 1 : cantidad);
            ra.addFlashAttribute("mensaje", nombre + " agregado a tu pedido (x" + cantidad + ").");
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cliente/carta#plato-" + idplato;
    }

    // lo mismo que "agregar", pero responde JSON para que la carta se actualice SIN
    // recargar la pagina
    @PostMapping("/carrito/agregar-rapido")
    @org.springframework.web.bind.annotation.ResponseBody
    public java.util.Map<String, Object> agregarRapido(@RequestParam("idplato") Integer idplato,
            @RequestParam(value = "cantidad", defaultValue = "1") Integer cantidad,
            HttpSession sesion) {
        java.util.Map<String, Object> respuesta = new java.util.LinkedHashMap<>();
        try {
            String nombre = carritoServicio.agregar(sesion, idplato, cantidad == null ? 1 : cantidad);
            CarritoServicio.Resumen resumen = carritoServicio.resumen(sesion);
            respuesta.put("ok", true);
            respuesta.put("mensaje", nombre + " agregado a tu pedido (x" + cantidad + ").");
            respuesta.put("platos", resumen.getCantidadPlatos());
            respuesta.put("total", resumen.getTotal());
            respuesta.put("enPlato", carritoServicio.obtener(sesion).get(idplato));
        } catch (IllegalArgumentException ex) {
            respuesta.put("ok", false);
            respuesta.put("mensaje", ex.getMessage());
        }
        return respuesta;
    }

    // ---- el carrito: revisar, cambiar cantidades y confirmar
    @GetMapping("/carrito")
    public String carrito(HttpSession sesion, Model model) {
        Cliente cliente = clienteRepository.findById(SesionUtil.idCliente(sesion)).orElseThrow(
                () -> new IllegalArgumentException("Invalido idcliente"));
        List<String> modos = new ArrayList<>();
        String modoCliente = null;
        for (ModoPago m : modoPagoRepository.findAll()) {
            modos.add(m.getNombre());
            if (m.getIdmodo().equals(cliente.getIdmodo())) {
                modoCliente = m.getNombre();
            }
        }
        model.addAttribute("resumen", carritoServicio.resumen(sesion));
        model.addAttribute("cliente", cliente);
        model.addAttribute("modos", modos);
        // lo que el cliente ya tenia escrito si hubo un error al confirmar; si no, sus
        // datos de siempre
        if (!model.asMap().containsKey("formDireccion")) {
            model.addAttribute("formDireccion", cliente.getDireccion());
            model.addAttribute("formTelefono", cliente.getTelefono());
            model.addAttribute("formPago", modoCliente);
        }
        return "cliente/carrito";
    }

    @PostMapping("/carrito/cambiar")
    public String cambiar(@RequestParam("idplato") Integer idplato, @RequestParam("cambio") Integer cambio,
            HttpSession sesion) {
        carritoServicio.cambiar(sesion, idplato, cambio > 0 ? 1 : -1);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/quitar")
    public String quitar(@RequestParam("idplato") Integer idplato, HttpSession sesion) {
        carritoServicio.quitar(sesion, idplato);
        return "redirect:/cliente/carrito";
    }

    @PostMapping("/carrito/vaciar")
    public String vaciar(HttpSession sesion, RedirectAttributes ra) {
        carritoServicio.vaciar(sesion);
        ra.addFlashAttribute("mensaje", "Vaciaste tu carrito.");
        return "redirect:/cliente/carta";
    }

    // ---- confirmar: aqui el pedido se guarda en MySQL y se vacia el carrito
    @PostMapping("/pedidos/confirmar")
    public String confirmar(@RequestParam("direccion") String direccion, @RequestParam("telefono") String telefono,
            @RequestParam("pago") String pago,
            @RequestParam(value = "ubicacion", required = false) String ubicacion,
            HttpSession sesion, RedirectAttributes ra) {
        try {
            Pedido pedido = pedidoServicio.confirmar(SesionUtil.idCliente(sesion), carritoServicio.obtener(sesion),
                    direccion, telefono, pago, ubicacion);
            carritoServicio.vaciar(sesion);
            ra.addFlashAttribute("mensaje", "¡Listo! Recibimos tu pedido. Aquí puedes seguirlo paso a paso.");
            return "redirect:/cliente/pedidos/" + pedido.getIdpedido();
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            ra.addFlashAttribute("formDireccion", direccion);
            ra.addFlashAttribute("formTelefono", telefono);
            ra.addFlashAttribute("formPago", pago);
            ra.addFlashAttribute("formUbicacion", ubicacion);
            return "redirect:/cliente/carrito";
        }
    }
}
