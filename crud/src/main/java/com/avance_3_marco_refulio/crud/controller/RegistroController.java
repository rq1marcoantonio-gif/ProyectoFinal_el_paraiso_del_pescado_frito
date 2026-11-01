package com.avance_3_marco_refulio.crud.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.avance_3_marco_refulio.crud.config.SeguridadClave;
import com.avance_3_marco_refulio.crud.config.ValidadorCliente;
import com.avance_3_marco_refulio.crud.model.Cliente;
import com.avance_3_marco_refulio.crud.model.ModoPago;
import com.avance_3_marco_refulio.crud.model.Zona;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.ModoPagoRepository;
import com.avance_3_marco_refulio.crud.repository.ZonaRepository;

// Registro que hace el propio cliente desde la pantalla de acceso.
// Entra siempre con perfil Cliente; el administrador luego decide si lo deja o lo da de baja.
@Controller
public class RegistroController {

    private final ClienteRepository clienteRepository;
    private final ZonaRepository zonaRepository;
    private final ModoPagoRepository modoPagoRepository;
    private final ValidadorCliente validador;

    public RegistroController(ClienteRepository clienteRepository, ZonaRepository zonaRepository,
                              ModoPagoRepository modoPagoRepository, ValidadorCliente validador) {
        this.clienteRepository = clienteRepository;
        this.zonaRepository = zonaRepository;
        this.modoPagoRepository = modoPagoRepository;
        this.validador = validador;
    }

    private void cargarCombos(Model model) {
        Map<Integer, String> zonas = new LinkedHashMap<>();
        for (Zona z : zonaRepository.findAll()) {
            zonas.put(z.getIdzona(), z.getNombre());
        }
        Map<Integer, String> modos = new LinkedHashMap<>();
        for (ModoPago m : modoPagoRepository.findAll()) {
            modos.put(m.getIdmodo(), m.getNombre());
        }
        model.addAttribute("zonasMap", zonas);
        model.addAttribute("modosMap", modos);
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("clientesc", new Cliente());
        cargarCombos(model);
        return "registro";
    }

    @PostMapping("/registro")
    public String registrar(@ModelAttribute("cliente") Cliente cliente,
                            @RequestParam(value = "confirmar", required = false) String confirmar,
                            Model model, RedirectAttributes ra) {
        // lo que llega de una pantalla publica no se toma por bueno: se fija lo importante
        cliente.setIdcliente(null);
        cliente.setEstado("Activo");
        cliente.setNombres(recortar(cliente.getNombres()));
        cliente.setApellidos(recortar(cliente.getApellidos()));
        cliente.setTelefono(recortar(cliente.getTelefono()));
        cliente.setCorreo(cliente.getCorreo() == null ? null : cliente.getCorreo().trim().toLowerCase());
        cliente.setDireccion(recortar(cliente.getDireccion()));
        cliente.setDni(recortar(cliente.getDni()));
        if (cliente.getAceptaTerminos() == null) {
            cliente.setAceptaTerminos(false);
        }

        String problema = validador.validar(cliente, null, true);
        if (problema == null && (confirmar == null || !confirmar.equals(cliente.getContrasena()))) {
            problema = "Las dos contraseñas no coinciden.";
        }
        if (problema != null) {
            cliente.setContrasena(null);
            model.addAttribute("clientesc", cliente);
            if (ValidadorCliente.MENSAJE_EDAD.equals(problema)) {
                model.addAttribute("errorEdad", problema);
            } else {
                model.addAttribute("error", problema);
            }
            cargarCombos(model);
            return "registro";
        }
        try {
            cliente.setContrasena(SeguridadClave.cifrar(cliente.getContrasena()));
            clienteRepository.save(cliente);
        } catch (DataIntegrityViolationException ex) {
            cliente.setContrasena(null);
            model.addAttribute("clientesc", cliente);
            model.addAttribute("error", "No se pudo registrar: revisa que tu DNI y tu correo no estén ya registrados.");
            cargarCombos(model);
            return "registro";
        }
        ra.addFlashAttribute("mensaje", "¡Listo! Tu cuenta fue creada. Ya puedes ingresar con tu DNI o correo.");
        return "redirect:/login";
    }

    private String recortar(String s) {
        return s == null ? null : s.trim();
    }
}
