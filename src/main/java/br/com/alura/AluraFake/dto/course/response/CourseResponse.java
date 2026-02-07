package br.com.alura.AluraFake.dto.course.response;

import br.com.alura.AluraFake.dto.user.response.UserResponse;

public record CourseResponse(
        Long id,
        String title,
        UserResponse instructor
) {
}
