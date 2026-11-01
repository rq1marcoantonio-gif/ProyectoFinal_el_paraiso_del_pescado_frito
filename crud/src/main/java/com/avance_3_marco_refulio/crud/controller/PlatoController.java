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

import com.avance_3_marco_refulio.crud.model.Categoria;
import com.avance_3_marco_refulio.crud.model.Plato;
import com.avance_3_marco_refulio.crud.repository.CategoriaRepository;
import com.avance_3_marco_refulio.crud.repository.PlatoRepository;

@Controller
@RequestMapping("/platos")
public class PlatoController {

    private final PlatoRepository platoRepository;
    private final CategoriaRepository categoriaRepository;

    public PlatoController(PlatoRepository platoRepository, CategoriaRepository categoriaRepository) {
        this.platoRepository = platoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // ---- listas desplegables (id -> texto que se muestra)
    private Map<Integer, String> mapaCategorias() {
        Map<Integer, String> mapa = new LinkedHashMap<>();
        for (Categoria c : categoriaRepository.findAll()) {
            mapa.put(c.getIdcategoria(), c.getNombre());
        }
        return mapa;
    }

    private void cargarCombos(Model model) {
        model.addAttribute("categoriasMap", mapaCategorias());
    }

    @GetMapping
    public String listarPlatos(Model model) {
        model.addAttribute("platosL", platoRepository.findAll());
        cargarCombos(model);
        return "platos/listar";
    }

    // creacion de registros de platos
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("platosc", new Plato());
        cargarCombos(model);
        return "platos/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearPlato(@ModelAttribute("plato") Plato plato, RedirectAttributes ra) {
        try {
            platoRepository.save(plato);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/platos";
    }

    // edicion de registros de platos
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("platosE", platoRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idplato: " + id)));
        cargarCombos(model);
        return "platos/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarPlato(@PathVariable("id") Integer id, @ModelAttribute("plato") Plato plato, RedirectAttributes ra) {
        try {
            plato.setIdplato(id);
            platoRepository.save(plato);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/platos";
    }

    // eliminacion de registros de platos
    @GetMapping("/eliminar/{id}")
    public String eliminarPlato(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            platoRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/platos";
    }
}
