package com.portalacademico.repository;

import com.portalacademico.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    List<Professor> findAllByOrderByNomeAsc();

    Optional<Professor> findByMateria(String materia);

    boolean existsByNome(String nome);

    boolean existsByMateria(String materia);

    boolean existsByNomeAndIdNot(String nome, Long id);

    boolean existsByMateriaAndIdNot(String materia, Long id);
}
