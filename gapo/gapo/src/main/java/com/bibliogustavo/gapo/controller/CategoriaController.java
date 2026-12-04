package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.model.Categoria;
import com.bibliogustavo.gapo.repository.CategoriaRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaRepository repository;

    public CategoriaController(CategoriaRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("categorias", repository.findAll());
        return "categorias/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("categoria", new Categoria());
        return "categorias/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return repository.findById(id)
                .map(item -> {
                    model.addAttribute("categoria", item);
                    return "categorias/formulario";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("erro", "Categoria não encontrada.");
                    return "redirect:/categorias";
                });
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("categoria") Categoria categoria, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "categorias/formulario";
        }
        boolean novo = categoria.getId() == null;
        repository.save(categoria);
        ra.addFlashAttribute("sucesso", novo ? "Categoria cadastrada com sucesso!" : "Categoria atualizada com sucesso!");
        return "redirect:/categorias";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            repository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Categoria excluída com sucesso!");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: há registros vinculados a esta categoria.");
        }
        return "redirect:/categorias";
    }
}
