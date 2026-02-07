package br.com.alura.AluraFake.dto.course.response;

public record CourseListResponse(
        Long id,
        String title,
        String status,
        String publishedAt,
        Integer numberOfTasks
) {
}
