package com.portalacademico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TurmaCriacaoRequest(
        @NotBlank(message = "O código da turma é obrigatório.")
        @Pattern(regexp = "[A-Za-z0-9]{1,20}", message = "O código deve ter de 1 a 20 letras ou números, sem espaços.")
        String codigo,

        @NotNull(message = "A lista de matérias é obrigatória.")
        @Size(min = 6, max = 6, message = "Informe exatamente 6 matérias, uma para cada aula.")
        List<@NotBlank(message = "A matéria não pode ser vazia.") String> materias
) {
}
