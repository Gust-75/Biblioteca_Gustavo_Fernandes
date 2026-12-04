package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.model.Autor;
import com.bibliogustavo.gapo.repository.AutorRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/autores")
public class AutorController {

    private final AutorRepository repository;

    public AutorController(AutorRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("autores", repository.findAll());
        return "autores/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("autor", new Autor());
        return "autores/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return repository.findById(id)
                .map(item -> {
                    model.addAttribute("autor", item);
                    return "autores/formulario";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("erro", "Autor não encontrado.");
                    return "redirect:/autores";
                });
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("autor") Autor autor, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "autores/formulario";
        }
        boolean novo = autor.getId() == null;
        repository.save(autor);
        ra.addFlashAttribute("sucesso", novo ? "Autor cadastrado com sucesso!" : "Autor atualizado com sucesso!");
        return "redirect:/autores";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            repository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Autor excluído com sucesso!");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: há registros vinculados a este registro.");
        }
        return "redirect:/autores";
    }
}
