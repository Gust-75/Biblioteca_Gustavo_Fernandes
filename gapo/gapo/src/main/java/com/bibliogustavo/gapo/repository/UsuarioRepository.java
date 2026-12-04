package com.bibliogustavo.gapo.repository;

import com.bibliogustavo.gapo.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
}
