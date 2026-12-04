package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.model.Autor;
import com.bibliogustavo.gapo.model.Categoria;
import com.bibliogustavo.gapo.model.Livro;
import com.bibliogustavo.gapo.repository.AutorRepository;
import com.bibliogustavo.gapo.repository.CategoriaRepository;
import com.bibliogustavo.gapo.repository.LivroRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/livros")
public class LivroController {

    private final LivroRepository repository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;

    public LivroController(LivroRepository repository, AutorRepository autorRepository,
                           CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
    }

    // READ: listagem
    @GetMapping
    public String listar(Model model) {
        model.addAttribute("livros", repository.findAll());
        return "livros/lista";
    }

    // CREATE: abre o formulário vazio
    @GetMapping("/novo")
    public String novo(Model model) {
        Livro livro = new Livro();
        garantirReferencias(livro);
        model.addAttribute("livro", livro);
        carregarOpcoes(model);
        return "livros/formulario";
    }

    // UPDATE: abre o mesmo formulário com o livro carregado do banco (findById)
    @GetMapping("/editar/{id}")
    public String editar(@PathVariable Long id, Model model, RedirectAttributes ra) {
        Optional<Livro> livro = repository.findById(id);
        if (livro.isEmpty()) {
            ra.addFlashAttribute("erro", "Livro não encontrado.");
            return "redirect:/livros";
        }
        garantirReferencias(livro.get());
        model.addAttribute("livro", livro.get());
        carregarOpcoes(model);
        return "livros/formulario";
    }

    // CREATE + UPDATE: save() decide pelo ID
    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("livro") Livro livro, BindingResult result,
                         Model model, RedirectAttributes ra) {

        Long autorId = livro.getAutor() != null ? livro.getAutor().getId() : null;
        Long categoriaId = livro.getCategoria() != null ? livro.getCategoria().getId() : null;

        if (autorId == null) {
            result.rejectValue("autor", "obrigatorio", "Selecione um autor.");
        }
        if (categoriaId == null) {
            result.rejectValue("categoria", "obrigatorio", "Selecione uma categoria.");
        }

        if (livro.getIsbn() != null && !livro.getIsbn().isBlank()) {
            Optional<Livro> existente = repository.findByIsbn(livro.getIsbn().trim());
            if (existente.isPresent() && !existente.get().getId().equals(livro.getId())) {
                result.rejectValue("isbn", "duplicado", "Já existe um livro com este ISBN.");
            }
        }

        if (result.hasErrors()) {
            garantirReferencias(livro);
            carregarOpcoes(model);
            return "livros/formulario";
        }

        Autor autor = autorRepository.findById(autorId).orElseThrow();
        Categoria categoria = categoriaRepository.findById(categoriaId).orElseThrow();

        // Na edição, parte do livro já persistido para não perder campos que
        // não estão no formulário (ex.: disponibilidade).
        Livro destino = livro.getId() == null
                ? new Livro()
                : repository.findById(livro.getId()).orElseThrow();

        destino.setTitulo(livro.getTitulo().trim());
        destino.setIsbn(livro.getIsbn().trim());
        destino.setAutor(autor);
        destino.setCategoria(categoria);

        repository.save(destino);
        ra.addFlashAttribute("sucesso",
                livro.getId() == null ? "Livro cadastrado com sucesso!" : "Livro atualizado com sucesso!");
        return "redirect:/livros";
    }

    // DELETE por ID (POST, para não excluir dados com um simples GET)
    @PostMapping("/excluir/{id}")
    public String excluir(@PathVariable Long id, RedirectAttributes ra) {
        try {
            repository.deleteById(id);
            ra.addFlashAttribute("sucesso", "Livro excluído com sucesso!");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erro", "Não é possível excluir: o livro possui empréstimos registrados.");
        }
        return "redirect:/livros";
    }

    private void carregarOpcoes(Model model) {
        model.addAttribute("autores", autorRepository.findAll());
        model.addAttribute("categorias", categoriaRepository.findAll());
    }

    /** Evita null em "autor.id"/"categoria.id" ao renderizar o formulário. */
    private void garantirReferencias(Livro livro) {
        if (livro.getAutor() == null) livro.setAutor(new Autor());
        if (livro.getCategoria() == null) livro.setCategoria(new Categoria());
    }
}
