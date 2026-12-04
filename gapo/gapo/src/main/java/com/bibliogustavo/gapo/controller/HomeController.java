package com.bibliogustavo.gapo.controller;

import com.bibliogustavo.gapo.repository.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final LivroRepository livros;
    private final AutorRepository autores;
    private final CategoriaRepository categorias;
    private final UsuarioRepository usuarios;
    private final EmprestimoRepository emprestimos;

    public HomeController(LivroRepository livros, AutorRepository autores, CategoriaRepository categorias,
                          UsuarioRepository usuarios, EmprestimoRepository emprestimos) {
        this.livros = livros;
        this.autores = autores;
        this.categorias = categorias;
        this.usuarios = usuarios;
        this.emprestimos = emprestimos;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("totalLivros", livros.count());
        model.addAttribute("totalAutores", autores.count());
        model.addAttribute("totalCategorias", categorias.count());
        model.addAttribute("totalUsuarios", usuarios.count());
        model.addAttribute("emprestimosAtivos", emprestimos.countByDataDevolucaoIsNull());
        return "index";
    }
}
