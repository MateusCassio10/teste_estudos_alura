package br.com.alura.AluraFake.dto.task.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TaskOptionRequest(
        
        @NotNull(message = "O campo isCorrect não pode ser nulo!")
        Boolean isCorrect,
        
        @NotNull(message = "A opção não pode ser nula!")
        @Size(min = 4, max = 80, message = "A opção deve ter de 4 a 80 caracteres")
        String option
) {
}
