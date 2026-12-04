package com.bibliogustavo.gapo.repository;

import com.bibliogustavo.gapo.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorRepository extends JpaRepository<Autor, Long> {
}
