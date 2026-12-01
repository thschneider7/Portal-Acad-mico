package com.portalacademico.repository;

import com.portalacademico.model.Aula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AulaRepository extends JpaRepository<Aula, Long> {

    List<Aula> findByProfessorIdOrderByTurmaCodigoAscNumeroAsc(Long professorId);

    boolean existsByProfessorId(Long professorId);
}
