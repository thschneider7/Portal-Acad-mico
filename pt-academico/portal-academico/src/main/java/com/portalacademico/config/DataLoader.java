package com.portalacademico.config;

import com.portalacademico.model.Aula;
import com.portalacademico.model.Professor;
import com.portalacademico.model.Turma;
import com.portalacademico.repository.AulaRepository;
import com.portalacademico.repository.ProfessorRepository;
import com.portalacademico.repository.TurmaRepository;
import com.portalacademico.service.Horarios;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private record DadosProfessor(String tratamento, String nome, String materia) {
    }

    private record DadosTurma(String codigo, List<String> materias) {
    }

    private static final List<DadosProfessor> PROFESSORES = List.of(
            new DadosProfessor("Profª.", "Marina Alves", "Língua Portuguesa"),
            new DadosProfessor("Prof.", "Rafael Nunes", "Matemática"),
            new DadosProfessor("Profª.", "Camila Duarte", "Biologia"),
            new DadosProfessor("Prof.", "Diego Prado", "História"),
            new DadosProfessor("Profª.", "Beatriz Lima", "Geografia"),
            new DadosProfessor("Prof.", "André Souza", "Educação Física"),
            new DadosProfessor("Prof.", "Lucas Ferreira", "Física"),
            new DadosProfessor("Profª.", "Patrícia Gomes", "Química"),
            new DadosProfessor("Prof.", "Eduardo Martins", "Filosofia"),
            new DadosProfessor("Profª.", "Juliana Costa", "Língua Inglesa"),
            new DadosProfessor("Prof.", "Fernando Rocha", "Sociologia"),
            new DadosProfessor("Profª.", "Renata Silva", "Literatura"),
            new DadosProfessor("Prof.", "Gabriel Torres", "Redação"),
            new DadosProfessor("Profª.", "Helena Viana", "Artes")
    );

    private static final List<DadosTurma> TURMAS = List.of(
            new DadosTurma("1M1", List.of(
                    "Língua Portuguesa", "Matemática", "Biologia", "História", "Geografia", "Educação Física")),
            new DadosTurma("2M2", List.of(
                    "Matemática", "Física", "Química", "Língua Portuguesa", "Filosofia", "Língua Inglesa")),
            new DadosTurma("3M3", List.of(
                    "Matemática", "Química", "Sociologia", "Literatura", "Redação", "Artes"))
    );

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;
    private final AulaRepository aulaRepository;

    public DataLoader(TurmaRepository turmaRepository, ProfessorRepository professorRepository,
                      AulaRepository aulaRepository) {
        this.turmaRepository = turmaRepository;
        this.professorRepository = professorRepository;
        this.aulaRepository = aulaRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Atualiza registros de bancos H2 já existentes, criados antes do campo dias_semana.
        List<Aula> aulasExistentes = aulaRepository.findAll();
        boolean houveAtualizacao = false;
        for (Aula aula : aulasExistentes) {
            if (aula.getDiasSemana() == null || aula.getDiasSemana().isBlank()) {
                aula.setDiasSemana("Segunda-feira a sexta-feira");
                houveAtualizacao = true;
            }
        }
        if (houveAtualizacao) {
            aulaRepository.saveAll(aulasExistentes);
        }

        if (turmaRepository.count() > 0) {
            log.info("Banco já populado ({} turmas, {} professores). Carga inicial ignorada.",
                    turmaRepository.count(), professorRepository.count());
            return;
        }

        Map<String, Professor> professorPorMateria = new HashMap<>();
        for (DadosProfessor dados : PROFESSORES) {
            Professor professor = professorRepository.save(
                    new Professor(dados.nome(), dados.tratamento(), dados.materia()));
            professorPorMateria.put(professor.getMateria(), professor);
        }

        for (DadosTurma dados : TURMAS) {
            Turma turma = new Turma(dados.codigo());
            for (int i = 0; i < dados.materias().size(); i++) {
                Professor professor = professorPorMateria.get(dados.materias().get(i));
                turma.adicionarAula(new Aula(i + 1, Horarios.daAula(i + 1), professor));
            }
            turmaRepository.save(turma);
        }

        log.info("Carga inicial concluída: {} professores e {} turmas.",
                professorRepository.count(), turmaRepository.count());
    }
}
