package br.com.alura.AluraFake.dto.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCourseRequest(
        
        @NotBlank(message = "O título não pode estar em branco!")
        @Size(min = 3, max = 100, message = "O título deve ter entre 3 e 100 caracteres")
        String title,
        
        @NotBlank(message = "A descrição não pode estar em branco!")
        @Size(min = 10, max = 500, message = "A descrição deve ter entre 10 e 500 caracteres")
        String description
) {
}
