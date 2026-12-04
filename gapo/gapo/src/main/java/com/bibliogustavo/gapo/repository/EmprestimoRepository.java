package com.bibliogustavo.gapo.repository;

import com.bibliogustavo.gapo.model.Emprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {
    long countByDataDevolucaoIsNull();
}
