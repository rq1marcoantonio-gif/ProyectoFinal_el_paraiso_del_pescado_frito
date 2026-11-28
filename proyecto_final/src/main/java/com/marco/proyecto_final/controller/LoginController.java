package com.marco.proyecto_final.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.marco.proyecto_final.config.AccesoInterceptor;
import com.marco.proyecto_final.config.SeguridadClave;
import com.marco.proyecto_final.config.SesionesActivas;
import com.marco.proyecto_final.model.Cliente;
import com.marco.proyecto_final.model.Usuario;
import com.marco.proyecto_final.repository.ClienteRepository;
import com.marco.proyecto_final.repository.UsuarioRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final SesionesActivas sesionesActivas;

    public LoginController(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository,
                           SesionesActivas sesionesActivas) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.sesionesActivas = sesionesActivas;
    }

    // pantalla de acceso
    @GetMapping("/login")
    public String mostrarLogin(HttpServletRequest request, Model model,
                               @RequestParam(value = "salio", required = false) String salio,
                               @RequestParam(value = "baja", required = false) String baja) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null && sesion.getAttribute("sesionId") != null) {
            return "redirect:/";
        }
        if (salio != null) {
            model.addAttribute("mensaje", "Cerraste tu sesión correctamente.");
        }
        if (baja != null) {
            model.addAttribute("error", "Tu cuenta fue dada de baja. Comunícate con el restaurante.");
        }
        return "login";
    }

    // valida el usuario (DNI o correo) y la clave contra la tabla clientes de MySQL
    @PostMapping("/login")
    public String entrar(@RequestParam("usuario") String usuario, @RequestParam("clave") String clave,
                         HttpServletRequest request, Model model) {
        String dato = usuario == null ? "" : usuario.trim();
        Cliente cliente = dato.isEmpty() ? null : clienteRepository.findByDniOrCorreo(dato, dato).orElse(null);

        // mismo mensaje si falla el usuario o la clave, para no dar pistas
        if (cliente == null || !SeguridadClave.coincide(clave, cliente.getContrasena())) {
            model.addAttribute("error", "Usuario o contraseña incorrectos.");
            model.addAttribute("usuarioEscrito", dato);
            return "login";
        }
        if (!"Activo".equals(cliente.getEstado())) {
            model.addAttribute("error", "Tu cuenta está dada de baja. Comunícate con el restaurante.");
            model.addAttribute("usuarioEscrito", dato);
            return "login";
        }

        // el perfil sale de la tabla usuarios; si no tiene fila ahi, entra como Cliente
        String rol = usuarioRepository.findByIdcliente(cliente.getIdcliente())
                .map(Usuario::getEstado).orElse(AccesoInterceptor.CLIENTE);

        HttpSession sesion = request.getSession(true);
        request.changeSessionId();
        sesion.setAttribute("sesionId", cliente.getIdcliente());
        sesion.setAttribute("sesionNombre", cliente.getNombres() + " " + cliente.getApellidos());
        sesion.setAttribute("sesionRol", rol);
        sesion.setMaxInactiveInterval(30 * 60);
        sesionesActivas.marcar(cliente.getIdcliente());

        // segun el perfil detectado: ambiente del administrador o del cliente
        return AccesoInterceptor.ADMIN.equals(rol) ? "redirect:/" : "redirect:/cliente";
    }

    @GetMapping("/logout")
    public String salir(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesionesActivas.quitar((Integer) sesion.getAttribute("sesionId"));
            sesion.invalidate();
        }
        return "redirect:/login?salio";
    }
}
