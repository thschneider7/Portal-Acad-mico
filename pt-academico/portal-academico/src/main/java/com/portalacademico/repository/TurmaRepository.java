package com.portalacademico.repository;

import com.portalacademico.model.Turma;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TurmaRepository extends JpaRepository<Turma, Long> {

    @EntityGraph(attributePaths = {"aulas", "aulas.professor"})
    List<Turma> findAllByOrderByCodigoAsc();

    @EntityGraph(attributePaths = {"aulas", "aulas.professor"})
    Optional<Turma> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);
}
