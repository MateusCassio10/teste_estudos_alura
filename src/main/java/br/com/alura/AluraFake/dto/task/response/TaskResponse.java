package br.com.alura.AluraFake.dto.task.response;

import br.com.alura.AluraFake.dto.course.response.CourseResponse;

import java.util.List;

public record TaskResponse(
        Long id,
        String statement,
        Integer order,
        CourseResponse course,
        List<TaskOptionResponse> options
) {
}
