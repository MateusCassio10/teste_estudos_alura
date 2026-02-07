package br.com.alura.AluraFake.dto.task.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateTaskRequest(

        @NotNull(message = "O id do curso não pode ser nulo!")
        Long courseId,

        @NotNull(message = "O enunciado não pode ser nulo!")
        @Size(min = 4, max = 255, message = "O enunciado deve ter de 4 a 255 caracteres")
        String statement,

        @NotNull(message = "A ordem não pode ser nula!")
        @Positive(message = "A ordem deve ser um número inteiro positivo")
        Integer order,

        @Valid
        List<TaskOptionRequest> options

) {
}
