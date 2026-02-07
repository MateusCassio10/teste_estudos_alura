package br.com.alura.AluraFake.controller;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.User;
import br.com.alura.AluraFake.dto.course.InstructorCourseReportDTOInterface;
import br.com.alura.AluraFake.dto.course.request.CreateCourseRequest;
import br.com.alura.AluraFake.dto.course.response.CourseListResponse;
import br.com.alura.AluraFake.dto.course.response.InstructorCourseReportResponse;
import br.com.alura.AluraFake.mapper.CourseMapper;
import br.com.alura.AluraFake.security.UserDetailsServiceImpl;
import br.com.alura.AluraFake.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserDetailsServiceImpl userDetailsService;
    private final CourseMapper courseMapper;

    @PostMapping("/new")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public void createCourse(@Valid @RequestBody CreateCourseRequest request) {
        log.info("Creating new course: {}", request.title());
        var instructor = userDetailsService.findByToken();
        courseService.createCourse(request, instructor);
    }

    @GetMapping("/all")
    @ResponseStatus(HttpStatus.OK)
    public List<CourseListResponse> getAllCourses() {
        log.info("Fetching all courses");
        var courses = courseService.findAllCourses();
        return courses.stream()
                .map(courseMapper::toCourseListResponse)
                .toList();
    }

    @PostMapping("/{id}/publish")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<Course> publishCourse(@PathVariable("id") Long courseId) {
        log.info("Publishing course with id: {}", courseId);
        var publishedCourse = courseService.publishCourse(courseId);
        return ResponseEntity.ok(publishedCourse);
    }

    @GetMapping("/instructor/{instructorId}/courses")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public InstructorCourseReportResponse getInstructorCoursesReport(
            @PathVariable("instructorId") Long instructorId
    ) {
        log.info("Fetching courses report for instructor: {}", instructorId);
        var reportData = courseService.findCoursesByInstructor(instructorId);
        
        if (reportData == null || reportData.isEmpty()) {
            return courseMapper.toInstructorCourseReportResponse(Collections.emptyList(), 0);
        }
        
        var courses = reportData.stream()
                .map(data -> new CourseListResponse(
                        data.getId(),
                        data.getTitle(),
                        data.getStatus(),
                        data.getPublishedAt(),
                        data.getNumberOfQuestion()
                ))
                .toList();
        
        var publishedCount = reportData.getFirst().getNumberOfCoursesPublished();
        
        return courseMapper.toInstructorCourseReportResponse(courses, publishedCount);
    }
}
