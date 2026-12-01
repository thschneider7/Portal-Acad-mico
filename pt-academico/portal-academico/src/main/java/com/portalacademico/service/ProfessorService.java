package com.portalacademico.service;

import com.portalacademico.dto.ProfessorDetalheResponse;
import com.portalacademico.dto.ProfessorRequest;
import com.portalacademico.dto.ProfessorResponse;
import com.portalacademico.exception.ConflitoException;
import com.portalacademico.exception.RecursoNaoEncontradoException;
import com.portalacademico.model.Aula;
import com.portalacademico.model.Professor;
import com.portalacademico.repository.AulaRepository;
import com.portalacademico.repository.ProfessorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final AulaRepository aulaRepository;

    public ProfessorService(ProfessorRepository professorRepository, AulaRepository aulaRepository) {
        this.professorRepository = professorRepository;
        this.aulaRepository = aulaRepository;
    }

    @Transactional(readOnly = true)
    public List<ProfessorResponse> listar() {
        return professorRepository.findAllByOrderByNomeAsc().stream().map(ProfessorResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ProfessorDetalheResponse buscar(Long id) {
        Professor professor = obter(id);
        List<Aula> aulas = aulaRepository.findByProfessorIdOrderByTurmaCodigoAscNumeroAsc(id);
        return ProfessorDetalheResponse.de(professor, aulas);
    }

    @Transactional
    public ProfessorResponse criar(ProfessorRequest request) {
        String nome = request.nome().trim();
        String materia = request.materia().trim();

        if (professorRepository.existsByNome(nome)) {
            throw new ConflitoException("Já existe um professor com o nome " + nome + ".");
        }
        if (professorRepository.existsByMateria(materia)) {
            throw new ConflitoException("A matéria " + materia + " já possui um professor responsável.");
        }

        Professor professor = professorRepository.save(new Professor(nome, request.tratamento(), materia));
        return ProfessorResponse.de(professor);
    }

    @Transactional
    public ProfessorResponse atualizar(Long id, ProfessorRequest request) {
        Professor professor = obter(id);
        String nome = request.nome().trim();
        String materia = request.materia().trim();

        if (professorRepository.existsByNomeAndIdNot(nome, id)) {
            throw new ConflitoException("Já existe um professor com o nome " + nome + ".");
        }
        if (professorRepository.existsByMateriaAndIdNot(materia, id)) {
            throw new ConflitoException("A matéria " + materia + " já possui um professor responsável.");
        }

        professor.setNome(nome);
        professor.setTratamento(request.tratamento());
        professor.setMateria(materia);

        return ProfessorResponse.de(professorRepository.save(professor));
    }

    @Transactional
    public void excluir(Long id) {
        Professor professor = obter(id);

        if (aulaRepository.existsByProfessorId(id)) {
            throw new ConflitoException(
                    "O professor possui aulas cadastradas. Altere as turmas antes de excluí-lo.");
        }

        professorRepository.delete(professor);
    }

    private Professor obter(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor " + id + " não encontrado."));
    }
}
