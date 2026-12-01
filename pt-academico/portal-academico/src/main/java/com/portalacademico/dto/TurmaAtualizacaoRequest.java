package com.portalacademico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TurmaAtualizacaoRequest(
        @NotNull(message = "A lista de matérias é obrigatória.")
        @Size(min = 6, max = 6, message = "Informe exatamente 6 matérias, uma para cada aula.")
        List<@NotBlank(message = "A matéria não pode ser vazia.") String> materias
) {
}
