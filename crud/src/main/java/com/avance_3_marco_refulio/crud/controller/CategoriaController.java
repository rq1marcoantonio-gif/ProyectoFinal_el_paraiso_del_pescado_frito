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

import com.avance_3_marco_refulio.crud.model.Categoria;
import com.avance_3_marco_refulio.crud.repository.CategoriaRepository;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaRepository categoriaRepository;

    public CategoriaController(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }

    @GetMapping
    public String listarCategorias(Model model) {
        model.addAttribute("categoriasL", categoriaRepository.findAll());
        return "categorias/listar";
    }

    // creacion de registros de categorias
    @GetMapping("/nuevo")
    public String mostrarFormularioCrear(Model model) {
        model.addAttribute("categoriasc", new Categoria());
        return "categorias/crear";
    }

    // recibe los datos del formulario de creacion
    @PostMapping
    public String crearCategoria(@ModelAttribute("categoria") Categoria categoria, RedirectAttributes ra) {
        try {
            categoriaRepository.save(categoria);
            ra.addFlashAttribute("mensaje", "Registro guardado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo guardar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/categorias";
    }

    // edicion de registros de categorias
    @GetMapping("/editar/{id}")
    public String mostrarFormularioEditar(@PathVariable("id") Integer id, Model model) {
        model.addAttribute("categoriasE", categoriaRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Invalido idcategoria: " + id)));
        return "categorias/editar";
    }

    // recibe los datos del formulario de edicion
    @PostMapping("/actualizar/{id}")
    public String actualizarCategoria(@PathVariable("id") Integer id, @ModelAttribute("categoria") Categoria categoria, RedirectAttributes ra) {
        try {
            categoria.setIdcategoria(id);
            categoriaRepository.save(categoria);
            ra.addFlashAttribute("mensaje", "Registro actualizado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se pudo actualizar: revisa que no repitas datos que deben ser únicos.");
        }
        return "redirect:/categorias";
    }

    // eliminacion de registros de categorias
    @GetMapping("/eliminar/{id}")
    public String eliminarCategoria(@PathVariable("id") Integer id, RedirectAttributes ra) {
        try {
            categoriaRepository.deleteById(id);
            ra.addFlashAttribute("mensaje", "Registro eliminado correctamente.");
        } catch (DataIntegrityViolationException ex) {
            ra.addFlashAttribute("error", "No se puede eliminar porque tiene registros relacionados en otras tablas.");
        }
        return "redirect:/categorias";
    }
}
