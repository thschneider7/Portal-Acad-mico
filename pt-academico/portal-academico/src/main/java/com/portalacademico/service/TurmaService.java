package com.portalacademico.service;

import com.portalacademico.dto.TurmaAtualizacaoRequest;
import com.portalacademico.dto.TurmaCriacaoRequest;
import com.portalacademico.dto.TurmaResponse;
import com.portalacademico.exception.ConflitoException;
import com.portalacademico.exception.RecursoNaoEncontradoException;
import com.portalacademico.exception.RequisicaoInvalidaException;
import com.portalacademico.model.Aula;
import com.portalacademico.model.Professor;
import com.portalacademico.model.Turma;
import com.portalacademico.repository.ProfessorRepository;
import com.portalacademico.repository.TurmaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class TurmaService {

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final TurmaRepository turmaRepository;
    private final ProfessorRepository professorRepository;

    public TurmaService(TurmaRepository turmaRepository, ProfessorRepository professorRepository) {
        this.turmaRepository = turmaRepository;
        this.professorRepository = professorRepository;
    }

    @Transactional(readOnly = true)
    public List<TurmaResponse> listar() {
        return turmaRepository.findAllByOrderByCodigoAsc().stream().map(TurmaResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public TurmaResponse buscar(String codigo) {
        return TurmaResponse.de(obter(codigo));
    }

    @Transactional
    public TurmaResponse criar(TurmaCriacaoRequest request) {
        String codigo = normalizarCodigo(request.codigo());

        if (turmaRepository.existsByCodigo(codigo)) {
            throw new ConflitoException("Já existe uma turma com o código " + codigo + ".");
        }

        List<Professor> professores = resolverProfessores(request.materias());

        Turma turma = new Turma(codigo);
        for (int i = 0; i < professores.size(); i++) {
            int numero = i + 1;
            turma.adicionarAula(new Aula(numero, Horarios.daAula(numero), professores.get(i)));
        }

        return TurmaResponse.de(turmaRepository.save(turma));
    }

    @Transactional
    public TurmaResponse atualizar(String codigo, TurmaAtualizacaoRequest request) {
        Turma turma = obter(codigo);
        List<Professor> professores = resolverProfessores(request.materias());

        for (Aula aula : turma.getAulas()) {
            aula.setProfessor(professores.get(aula.getNumero() - 1));
        }

        return TurmaResponse.de(turmaRepository.save(turma));
    }

    @Transactional
    public void excluir(String codigo) {
        turmaRepository.delete(obter(codigo));
    }

    private Turma obter(String codigo) {
        String normalizado = normalizarCodigo(codigo);
        return turmaRepository.findByCodigo(normalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Turma " + normalizado + " não encontrada."));
    }

    private List<Professor> resolverProfessores(List<String> materias) {
        Map<String, Professor> porMateria = new HashMap<>();
        for (Professor professor : professorRepository.findAll()) {
            porMateria.put(chave(professor.getMateria()), professor);
        }

        List<Professor> resolvidos = new ArrayList<>();
        List<String> desconhecidas = new ArrayList<>();

        for (String materia : materias) {
            Professor professor = porMateria.get(chave(materia));
            if (professor == null) {
                desconhecidas.add(materia.trim());
            } else {
                resolvidos.add(professor);
            }
        }

        if (!desconhecidas.isEmpty()) {
            throw new RequisicaoInvalidaException(
                    "Matéria sem professor cadastrado: " + String.join(", ", desconhecidas) + ".");
        }

        return resolvidos;
    }

    private String chave(String materia) {
        return materia.trim().toLowerCase(PT_BR);
    }

    private String normalizarCodigo(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase(PT_BR);
    }
}
