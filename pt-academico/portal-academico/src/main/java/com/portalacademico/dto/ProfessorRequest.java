package com.portalacademico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfessorRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
        String nome,

        @NotBlank(message = "O tratamento é obrigatório.")
        @Pattern(regexp = "Prof\\.|Profª\\.", message = "O tratamento deve ser \"Prof.\" ou \"Profª.\".")
        String tratamento,

        @NotBlank(message = "A matéria é obrigatória.")
        @Size(max = 100, message = "A matéria deve ter no máximo 100 caracteres.")
        String materia
) {
}
