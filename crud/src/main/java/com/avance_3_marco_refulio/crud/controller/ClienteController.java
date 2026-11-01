package com.avance_3_marco_refulio.crud.controller;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.avance_3_marco_refulio.crud.config.SeguridadClave;
import com.avance_3_marco_refulio.crud.config.ValidadorCliente;
import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.model.ModoPago;
import com.avance_3_marco_refulio.crud.model.Usuario;
import com.avance_3_marco_refulio.crud.model.Zona;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.ModoPagoRepository;
import com.avance_3_marco_refulio.crud.repository.UsuarioRepository;
import com.avance_3_marco_refulio.crud.repository.ZonaRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ValidadorCliente validador;

    public ClienteController(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
            ModoPagoRepository modoPagoRepository, UsuarioRepository usuarioRepository,
            ValidadorCliente validador) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.usuarioRepository = usuarioRepository;
        this.validador = validador;
    }

    // ---- listas desplegables que se jalan de MySQL (id -> texto que se muestra)
    private Map<Integer, String> mapaZonas() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Zona z : zonaRepository.findAll()) {
            mapa.put(z.getIdzona(), z.getNombre());
        }
        return mapa;
    }

    private Map<Integer, String> mapaModosPago() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (ModoPago m : modoPagoRepository.findAll()) {
            mapa.put(m.getIdmodo(), m.getNombre());
        }
        return mapa;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("zonasMap", mapaZonas());
        model.addAttribute("modosMap", mapaModosPago());
    }

    @GetMapping
    public String listarClientes(Model model) {
        model.addAttribute("clientesL", clienteRepository.findAll());
        cargarCombos(model);
        return "clientes/listar";
    }

    // creacion de registros de clientes
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("clientesc", new Cliente());
        cargarCombos(model);
        return "clientes/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearCliente(@ModelAttribute("cliente") Cliente cliente, Model model, RedirectAttributes ra) {
        limpiar(cliente);
        String problema = validador.validar(cliente, null, true);
        if (problema != null) {
            cliente.setContrasena(null);
            model.addAttribute("clientesc", cliente);
            if (ValidadorCliente.MENSAJE_EDAD.equals(problema)) {
                model.addAttribute("errorEdad", problema);
            } else {
                model.addAttribute("error", problema);
            }
            cargarCombos(model);
            return "clientes/crear";
        }
        try {
            cliente.setContrasena(SeguridadClave.cifrar(cliente.getContrasena()));
            cliente.setEstado("Activo");
            clienteRepository.save(cliente);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/clientes";
    }

    // edicion de registros de clientes
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        cliente.setContrasena(null); // la clave cifrada nunca viaja a la pantalla
        model.addAttribute("clientesE", cliente);
        cargarCombos(model);
        return "clientes/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarCliente(@PathVariable("id") Integer id, @ModelAttribute("cliente") Cliente cliente,
            Model model, HttpSession sesion, RedirectAttributes ra) {
        Cliente actual = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        limpiar(cliente);
        cliente.setIdcliente(id);
        if (cliente.getEstado() == null
                || !(cliente.getEstado().equals("Activo") || cliente.getEstado().equals("Baja"))) {
            cliente.setEstado(actual.getEstado());
        }

        String problema = validador.validar(cliente, id, false);
        if (problema == null && id.equals(sesion.getAttribute("sesionId")) && "Baja".equals(cliente.getEstado())) {
            problema = "No puedes darte de baja a ti mismo.";
        }
        if (problema != null) {
            cliente.setContrasena(null);
            model.addAttribute("clientesE", cliente);
            if (ValidadorCliente.MENSAJE_EDAD.equals(problema)) {
                model.addAttribute("errorEdad", problema);
            } else {
                model.addAttribute("error", problema);
            }
            cargarCombos(model);
            return "clientes/editar";
        }
        try {
            // si deja la clave en blanco se conserva la anterior; si escribe una nueva, se cifra
            String nueva = cliente.getContrasena();
            if (nueva == null || nueva.isEmpty()) {
                cliente.setContrasena(actual.getContrasena());
            } else {
                cliente.setContrasena(SeguridadClave.cifrar(nueva));
            }
            clienteRepository.save(cliente);
            sincronizarUsuario(cliente);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/clientes";
    }

    // dar de baja: el cliente se queda registrado pero ya no puede ingresar
    @GetMapping("/baja/{id}")
    public String darDeBaja(@PathVariable("id") Integer id, HttpSession sesion, RedirectAttributes ra) {
        if (id.equals(sesion.getAttribute("sesionId"))) {
            ra.addFlashAttribute("error", "No puedes darte de baja a ti mismo.");
            return "redirect:/clientes";
        }
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        cliente.setEstado("Baja");
        clienteRepository.save(cliente);
        ra.addFlashAttribute("mensaje", "El cliente fue dado de baja. Ya no podrá ingresar al sistema.");
        return "redirect:/clientes";
    }

    // reactivar a un cliente dado de baja
    @GetMapping("/alta/{id}")
    public String darDeAlta(@PathVariable("id") Integer id, RedirectAttributes ra) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalido idcliente: " + id));
        cliente.setEstado("Activo");
        clienteRepository.save(cliente);
        ra.addFlashAttribute("mensaje", "El cliente fue reactivado correctamente.");
        return "redirect:/clientes";
    }

    // eliminacion de registros de clientes
    @GetMapping("/eliminar/{id}")
    public String eliminarCliente(@PathVariable("id") Integer id, HttpSession sesion, RedirectAttributes ra) {
        if (id.equals(sesion.getAttribute("sesionId"))) {
            ra.addFlashAttribute("error", "No puedes eliminar tu propia cuenta mientras la estás usando.");
            return "redirect:/clientes";
        }
        try {
            clienteRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error",
                    "No se puede eliminar porque tiene registros relacionados en otras tablas. Mejor dalo de baja.");
        }
        return "redirect:/clientes";
    }

    // ---------------------------------------------------------------
    // Ayudas internas
    // ---------------------------------------------------------------

    // quita espacios sobrantes y deja el correo en minusculas
    private void limpiar(Cliente c) {
        c.setNombres(recortar(c.getNombres()));
        c.setApellidos(recortar(c.getApellidos()));
        c.setTelefono(recortar(c.getTelefono()));
        c.setCorreo(recortar(c.getCorreo()) == null ? null : recortar(c.getCorreo()).toLowerCase());
        c.setDireccion(recortar(c.getDireccion()));
        c.setDni(recortar(c.getDni()));
        if (c.getAceptaTerminos() == null) {
            c.setAceptaTerminos(false);
        }
    }

    private String recortar(String s) {
        return s == null ? null : s.trim();
    }

    private boolean vacio(String s) {
        return s == null || s.isEmpty();
    }

    // si el cliente tiene fila en "usuarios", se actualizan sus datos copiados
    private void sincronizarUsuario(Cliente c) {
        Optional<Usuario> fila = usuarioRepository.findByIdcliente(c.getIdcliente());
        if (fila.isPresent()) {
            Usuario u = fila.get();
            u.setDni(c.getDni());
            u.setEdad(c.getEdad());
            u.setNombreCompleto(c.getNombres() + " " + c.getApellidos());
            u.setDireccion(c.getDireccion());
            u.setTelefono(c.getTelefono());
            usuarioRepository.save(u);
        }
    }
}
