package br.com.alura.AluraFake.dto.course.response;

import java.util.List;

public record InstructorCourseReportResponse(
        List<CourseListResponse> courses,
        Integer numberOfCoursesPublished
) {
}
