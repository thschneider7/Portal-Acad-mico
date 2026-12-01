package com.portalacademico.dto;

import com.portalacademico.model.Turma;

import java.util.List;

public record TurmaResponse(Long id, String codigo, List<AulaResponse> aulas) {

    public static TurmaResponse de(Turma turma) {
        List<AulaResponse> aulas = turma.getAulas().stream().map(AulaResponse::de).toList();
        return new TurmaResponse(turma.getId(), turma.getCodigo(), aulas);
    }
}
