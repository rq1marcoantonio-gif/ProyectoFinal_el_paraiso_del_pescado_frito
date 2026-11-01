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
import com.avance_3_marco_refulio.crud.model.Mesa;
import com.avance_3_marco_refulio.crud.model.Reserva;
import com.avance_3_marco_refulio.crud.repository.ClienteRepository;
import com.avance_3_marco_refulio.crud.repository.MesaRepository;
import com.avance_3_marco_refulio.crud.repository.ReservaRepository;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    private final ReservaRepository reservaRepository;
    private final ClienteRepository clienteRepository;
    private final MesaRepository mesaRepository;

    public ReservaController(ReservaRepository reservaRepository, ClienteRepository clienteRepository, MesaRepository mesaRepository) {
        this.reservaRepository = reservaRepository;
        this.clienteRepository = clienteRepository;
        this.mesaRepository = mesaRepository;
    }

    // ---- listas desplegables (id -> texto que se muestra)
    private Map<Integer, String> mapaClientes() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Cliente c : clienteRepository.findAll()) {
            mapa.put(c.getIdcliente(), c.getNombres() + " " + c.getApellidos());
        }
        return mapa;
    }

    private Map<Integer, String> mapaMesas() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Mesa m : mesaRepository.findAll()) {
            mapa.put(m.getIdmesa(), "Mesa " + m.getNumero() + " (" + m.getCapacidad() + " personas)");
        }
        return mapa;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("clientesMap", mapaClientes());
        model.addAttribute("mesasMap", mapaMesas());
    }

    @GetMapping
    public String listarReservas(Model model) {
        model.addAttribute("reservasL", reservaRepository.findAll());
        cargarCombos(model);
        return "reservas/listar";
    }

    // creacion de registros de reservas
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("reservasc", new Reserva());
        cargarCombos(model);
        return "reservas/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearReserva(@ModelAttribute("reserva") Reserva reserva, RedirectAttributes ra) {
        try {
            reservaRepository.save(reserva);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/reservas";
    }

    // edicion de registros de reservas
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("reservasE", reservaRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idreserva: " + id)));
        cargarCombos(model);
        return "reservas/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarReserva(@PathVariable("id") Integer id, @ModelAttribute("reserva") Reserva reserva, RedirectAttributes ra) {
        try {
            reserva.setIdreserva(id);
            reservaRepository.save(reserva);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/reservas";
    }

    // eliminacion de registros de reservas
    @GetMapping("/eliminar/{id}")
    public String eliminarReserva(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            reservaRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/reservas";
    }
}
