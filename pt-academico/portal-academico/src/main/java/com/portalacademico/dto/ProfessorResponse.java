package com.portalacademico.dto;

import com.portalacademico.model.Professor;

public record ProfessorResponse(Long id, String tratamento, String nome, String materia) {

    public static ProfessorResponse de(Professor professor) {
        return new ProfessorResponse(
                professor.getId(),
                professor.getTratamento(),
                professor.getNome(),
                professor.getMateria());
    }
}
