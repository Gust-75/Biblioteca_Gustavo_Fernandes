package com.bibliogustavo.gapo.service;

import com.bibliogustavo.gapo.model.Emprestimo;
import com.bibliogustavo.gapo.model.Livro;
import com.bibliogustavo.gapo.model.Usuario;
import com.bibliogustavo.gapo.repository.EmprestimoRepository;
import com.bibliogustavo.gapo.repository.LivroRepository;
import com.bibliogustavo.gapo.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * Regras de negócio dos empréstimos (antecipa a ideia de Service da Aula 9).
 */
@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final UsuarioRepository usuarioRepository;

    public EmprestimoService(EmprestimoRepository emprestimoRepository,
                             LivroRepository livroRepository,
                             UsuarioRepository usuarioRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional
    public Emprestimo emprestar(Long livroId, Long usuarioId) {
        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado."));
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        if (!livro.isDisponivel()) {
            throw new IllegalStateException("Este livro já está emprestado.");
        }

        livro.setDisponivel(false);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setUsuario(usuario);
        emprestimo.setDataEmprestimo(LocalDate.now());
        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public void devolver(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));
        if (emprestimo.isDevolvido()) {
            throw new IllegalStateException("Este empréstimo já foi devolvido.");
        }
        emprestimo.setDataDevolucao(LocalDate.now());
        emprestimo.getLivro().setDisponivel(true);
    }

    @Transactional
    public void excluir(Long id) {
        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));
        if (!emprestimo.isDevolvido()) {
            emprestimo.getLivro().setDisponivel(true);
        }
        emprestimoRepository.delete(emprestimo);
    }
}
