package br.com.alura.AluraFake.mapper;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.User;
import br.com.alura.AluraFake.dto.course.InstructorCourseReportDTOInterface;
import br.com.alura.AluraFake.dto.course.request.CreateCourseRequest;
import br.com.alura.AluraFake.dto.course.response.CourseListResponse;
import br.com.alura.AluraFake.dto.course.response.CourseResponse;
import br.com.alura.AluraFake.dto.course.response.InstructorCourseReportResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface CourseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "instructor", source = "instructor")
    @Mapping(target = "status", constant = "BUILDING")
    @Mapping(target = "publishedAt", ignore = true)
    Course toEntity(CreateCourseRequest request, User instructor);

    CourseResponse toResponse(Course course);

    @Mapping(target = "numberOfTasks", source = "numberOfQuestion")
    CourseListResponse toCourseListResponse(InstructorCourseReportDTOInterface data);

    @Mapping(target = "status", source = "status")
    @Mapping(target = "publishedAt", source = "publishedAt", qualifiedByName = "formatDateTime")
    @Mapping(target = "numberOfTasks", expression = "java(0)")
    CourseListResponse toCourseListResponse(Course course);

    default InstructorCourseReportResponse toInstructorCourseReportResponse(
            List<CourseListResponse> courses,
            Integer numberOfCoursesPublished
    ) {
        return new InstructorCourseReportResponse(courses, numberOfCoursesPublished);
    }

    @Named("formatDateTime")
    default String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    @Named("countTasks")
    default Integer countTasks(Course course) {
        return 0; // Será implementado quando houver relacionamento @OneToMany
    }
}
