package com.avance_3_marco_refulio.crud.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.avance_3_marco_refulio.crud.config.AccesoInterceptor;
import com.avance_3_marco_refulio.crud.config.SesionesActivas;
import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.model.Usuario;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.UsuarioRepository;

import jakarta.servlet.http.HttpSession;

// Solo lo usa el administrador (el AccesoInterceptor bloquea a los demas perfiles)
@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final SesionesActivas sesionesActivas;

    public UsuarioController(UsuarioRepository usuarioRepository, ClienteRepository clienteRepository,
            SesionesActivas sesionesActivas) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.sesionesActivas = sesionesActivas;
    }

    // lista desplegable de DNI: sale de los clientes ya registrados
    private void cargarCombos(Model model) {
        model.addAttribute("clientesDni", clienteRepository.findAllByOrderByDniAsc());
    }

    @GetMapping
    public String listarUsuarios(Model model) {
        model.addAttribute("usuariosL", usuarioRepository.findAll());
        model.addAttribute("enLinea", sesionesActivas.enLinea());
        return "usuarios/listar";
    }

    // lo consulta la pagina cada pocos segundos para prender o apagar los iconos
    @GetMapping("/en-linea")
    @ResponseBody
    public List<Integer> clientesEnLinea() {
        return sesionesActivas.enLinea();
    }

    // creacion de registros de usuarios
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("usuariosc", new Usuario());
        cargarCombos(model);
        return "usuarios/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearUsuario(@ModelAttribute("usuario") Usuario usuario, Model model, RedirectAttributes ra) {
        String problema = completarYValidar(usuario, null);
        if (problema != null) {
            model.addAttribute("usuariosc", usuario);
            model.addAttribute("error", problema);
            cargarCombos(model);
            return "usuarios/crear";
        }
        try {
            usuarioRepository.save(usuario);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/usuarios";
    }

    // edicion de registros de usuarios
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("usuariosE", usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalido idusuario: " + id)));
        cargarCombos(model);
        return "usuarios/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarUsuario(@PathVariable("id") Integer id, @ModelAttribute("usuario") Usuario usuario,
            Model model, HttpSession sesion, RedirectAttributes ra) {
        usuario.setIdusuario(id);
        String problema = completarYValidar(usuario, id);
        if (problema == null && usuario.getIdcliente().equals(sesion.getAttribute("sesionId"))
                && !AccesoInterceptor.ADMIN.equals(usuario.getEstado())) {
            problema = "No puedes quitarte a ti mismo el perfil de Administrador.";
        }
        if (problema != null) {
            model.addAttribute("usuariosE", usuario);
            model.addAttribute("error", problema);
            cargarCombos(model);
            return "usuarios/editar";
        }
        try {
            usuarioRepository.save(usuario);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/usuarios";
    }

    // eliminacion de registros de usuarios
    @GetMapping("/eliminar/{id}")
    public String eliminarUsuario(@PathVariable("id") Integer id, HttpSession sesion, RedirectAttributes ra) {
        Optional<Usuario> fila = usuarioRepository.findById(id);
        if (fila.isPresent() && fila.get().getIdcliente().equals(sesion.getAttribute("sesionId"))) {
            ra.addFlashAttribute("error", "No puedes eliminar tu propio usuario mientras lo estás usando.");
            return "redirect:/usuarios";
        }
        try {
            usuarioRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/usuarios";
    }

    // Busca al cliente por el DNI elegido y copia SUS datos desde MySQL
    // (no se confia en lo que llegue escrito en el formulario).
    private String completarYValidar(Usuario u, Integer idActual) {
        if (u.getDni() == null || u.getDni().isBlank()) {
            return "Elige un DNI de la lista.";
        }
        Cliente c = clienteRepository.findByDni(u.getDni().trim()).orElse(null);
        if (c == null) {
            return "Ese DNI no está registrado en Clientes.";
        }
        String estado = u.getEstado();
        if (!AccesoInterceptor.CLIENTE.equals(estado) && !AccesoInterceptor.ADMIN.equals(estado)) {
            return "Elige el estado: Cliente o Administrador.";
        }
        Optional<Usuario> existente = usuarioRepository.findByIdcliente(c.getIdcliente());
        if (existente.isPresent() && !existente.get().getIdusuario().equals(idActual)) {
            return "Ese cliente ya tiene un usuario registrado.";
        }
        u.setIdcliente(c.getIdcliente());
        u.setDni(c.getDni());
        u.setEdad(c.getEdad());
        u.setNombreCompleto(c.getNombres() + " " + c.getApellidos());
        u.setDireccion(c.getDireccion());
        u.setTelefono(c.getTelefono());
        return null;
    }
}
