package com.bibliogustavo.gapo.repository;

import com.bibliogustavo.gapo.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
