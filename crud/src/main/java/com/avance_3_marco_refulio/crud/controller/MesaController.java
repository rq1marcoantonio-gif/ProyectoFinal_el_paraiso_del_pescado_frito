package com.avance_3_marco_refulio.crud.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.avance_3_marco_refulio.crud.model.Mesa;
import com.avance_3_marco_refulio.crud.repository.MesaRepository;

@Controller
@RequestMapping("/mesas")
public class MesaController {

    private final MesaRepository mesaRepository;

    public MesaController(MesaRepository mesaRepository) {
        this.mesaRepository = mesaRepository;
    }

    @GetMapping
    public String listarMesas(Model model) {
        model.addAttribute("mesasL", mesaRepository.findAll());
        return "mesas/listar";
    }

    // creacion de registros de mesas
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("mesasc", new Mesa());
        return "mesas/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearMesa(@ModelAttribute("mesa") Mesa mesa, RedirectAttributes ra) {
        try {
            mesaRepository.save(mesa);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/mesas";
    }

    // edicion de registros de mesas
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("mesasE", mesaRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idmesa: " + id)));
        return "mesas/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarMesa(@PathVariable("id") Integer id, @ModelAttribute("mesa") Mesa mesa, RedirectAttributes ra) {
        try {
            mesa.setIdmesa(id);
            mesaRepository.save(mesa);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/mesas";
    }

    // eliminacion de registros de mesas
    @GetMapping("/eliminar/{id}")
    public String eliminarMesa(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            mesaRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/mesas";
    }
}
