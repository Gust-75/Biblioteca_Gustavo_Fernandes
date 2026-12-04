package com.bibliogustavo.gapo.config;

import com.bibliogustavo.gapo.model.*;
import com.bibliogustavo.gapo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Popula o banco com alguns dados na primeira execução. */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner carregarDados(AutorRepository autores, CategoriaRepository categorias,
                                    LivroRepository livros, UsuarioRepository usuarios) {
        return args -> {
            if (livros.count() > 0) return;

            Autor tolkien = autor(autores, "J. R. R. Tolkien", "Britânica");
            Autor martin = autor(autores, "Robert C. Martin", "Americana");
            Autor orwell = autor(autores, "George Orwell", "Britânica");

            Categoria fantasia = categoria(categorias, "Fantasia");
            Categoria tecnologia = categoria(categorias, "Tecnologia");
            Categoria ficcao = categoria(categorias, "Ficção Distópica");

            livro(livros, "O Hobbit", "123456", tolkien, fantasia);
            livro(livros, "Clean Code", "456789", martin, tecnologia);
            livro(livros, "1984", "789012", orwell, ficcao);

            Usuario u = new Usuario();
            u.setNome("Maria Silva");
            u.setEmail("maria@exemplo.com");
            u.setMatricula("2024001");
            usuarios.save(u);
        };
    }

    private Autor autor(AutorRepository repo, String nome, String nac) {
        Autor a = new Autor();
        a.setNome(nome);
        a.setNacionalidade(nac);
        return repo.save(a);
    }

    private Categoria categoria(CategoriaRepository repo, String nome) {
        Categoria c = new Categoria();
        c.setNome(nome);
        return repo.save(c);
    }

    private void livro(LivroRepository repo, String titulo, String isbn, Autor a, Categoria c) {
        Livro l = new Livro();
        l.setTitulo(titulo);
        l.setIsbn(isbn);
        l.setAutor(a);
        l.setCategoria(c);
        repo.save(l);
    }
}
