package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.model.Usuario;
import com.bibliogustavo.gapo.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioRepository repository;

    public UsuarioController(UsuarioRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", repository.findAll());
        return "usuarios/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "usuarios/formulario";
    }

    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return repository.findById(id)
                .map(item -> {
                    model.addAttribute("usuario", item);
                    return "usuarios/formulario";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("erro", "Usuário não encontrado.");
                    return "redirect:/usuarios";
                });
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("usuario") Usuario usuario, BindingResult result,
                         RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "usuarios/formulario";
        }
        boolean novo = usuario.getId() == null;
        repository.save(usuario);
        ra.addFlashAttribute("sucesso", novo ? "Usuário cadastrado com sucesso!" : "Usuário atualizado com sucesso!");
        return "redirect:/usuarios";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            repository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Usuário excluído com sucesso!");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: há registros vinculados a este registro.");
        }
        return "redirect:/usuarios";
    }
}
