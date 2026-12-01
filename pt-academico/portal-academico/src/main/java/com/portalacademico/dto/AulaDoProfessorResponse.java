package com.portalacademico.dto;

import com.portalacademico.model.Aula;

public record AulaDoProfessorResponse(
        String turma,
        int numero,
        String diasSemana,
        String horario
) {

    public static AulaDoProfessorResponse de(Aula aula) {
        return new AulaDoProfessorResponse(
                aula.getTurma().getCodigo(),
                aula.getNumero(),
                aula.getDiasSemana(),
                aula.getHorario());
    }
}
