package com.portalacademico.dto;

import com.portalacademico.model.Aula;
import com.portalacademico.model.Professor;

import java.util.List;

public record ProfessorDetalheResponse(
        Long id,
        String tratamento,
        String nome,
        String materia,
        List<AulaDoProfessorResponse> aulas
) {

    public static ProfessorDetalheResponse de(Professor professor, List<Aula> aulas) {
        return new ProfessorDetalheResponse(
                professor.getId(),
                professor.getTratamento(),
                professor.getNome(),
                professor.getMateria(),
                aulas.stream().map(AulaDoProfessorResponse::de).toList());
    }
}
