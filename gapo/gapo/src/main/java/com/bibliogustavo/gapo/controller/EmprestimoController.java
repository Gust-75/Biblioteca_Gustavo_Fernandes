package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.repository.EmprestimoRepository;
import com.bibliogustavo.gapo.repository.LivroRepository;
import com.bibliogustavo.gapo.repository.UsuarioRepository;
import com.bibliogustavo.gapo.service.EmprestimoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/emprestimos")
public class EmprestimoController {

    private final EmprestimoRepository repository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;
    private final EmprestimoService service;

    public EmprestimoController(EmprestimoRepository repository, LivroRepository livroRepository,
                                UsuarioRepository usuarioRepository, EmprestimoService service) {
        this.repository = repository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("emprestimos", repository.findAll());
        return "emprestimos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("livros", livroRepository.findByDisponivelTrue());
        model.addAttribute("usuarios", usuarioRepository.findAll());
        return "emprestimos/formulario";
    }

    @PostMapping("/salvar")
    public String salvar(@RequestParam(required = false) Long livroId,
                         @RequestParam(required = false) Long usuarioId,
                         RedirectAttributes ra) {
        if (livroId == null || usuarioId == null) {
            ra.addFlashAttribute("erro", "Selecione o livro e o usuário.");
            return "redirect:/emprestimos/novo";
        }
        try {
            service.emprestar(livroId, usuarioId);
            ra.addFlashAttribute("sucesso", "Empréstimo registrado com sucesso!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erro", e.getMessage());
            return "redirect:/emprestimos/novo";
        }
        return "redirect:/emprestimos";
    }

    @PostMapping("/devolver/{id}")
    public String devolver(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.devolver(id);
            ra.addFlashAttribute("sucesso", "Devolução registrada com sucesso!");
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }

    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.excluir(id);
            ra.addFlashAttribute("sucesso", "Registro de empréstimo excluído.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/emprestimos";
    }
}
