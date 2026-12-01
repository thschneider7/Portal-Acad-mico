package com.portalacademico.dto;

import com.portalacademico.model.Aula;
import com.portalacademico.model.Professor;

public record AulaResponse(int numero, String horario, String materia, Long professorId, String professor) {

    public static AulaResponse de(Aula aula) {
        Professor p = aula.getProfessor();
        return new AulaResponse(
                aula.getNumero(),
                aula.getHorario(),
                p.getMateria(),
                p.getId(),
                p.getTratamento() + " " + p.getNome());
    }
}
