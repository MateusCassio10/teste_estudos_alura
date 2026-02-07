package br.com.alura.AluraFake.service;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.User;
import br.com.alura.AluraFake.domain.enums.CourseStatus;
import br.com.alura.AluraFake.domain.enums.TaskType;
import br.com.alura.AluraFake.dto.course.InstructorCourseReportDTOInterface;
import br.com.alura.AluraFake.dto.course.request.CreateCourseRequest;
import br.com.alura.AluraFake.exception.ObjectNotFoundException;
import br.com.alura.AluraFake.mapper.CourseMapper;
import br.com.alura.AluraFake.repositories.CourseRepository;
import br.com.alura.AluraFake.repositories.TaskRepository;
import br.com.alura.AluraFake.repositories.UserRepository;
import br.com.alura.AluraFake.util.FormatUtil;
import br.com.alura.AluraFake.validator.CourseValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final CourseValidator courseValidator;
    private final CourseMapper courseMapper;

    @Transactional
    public void createCourse(CreateCourseRequest request, User instructor) {
        log.info("Creating course '{}' for instructor id: {}", request.title(), instructor.getId());
        
        var course = courseMapper.toEntity(request, instructor);
        var savedCourse = courseRepository.save(course);
        
        log.info("Course created successfully with id: {}", savedCourse.getId());
    }

    @Transactional(readOnly = true)
    public List<Course> findAllCourses() {
        log.info("Finding all courses");
        return courseRepository.findAll();
    }

    @Transactional
    public Course publishCourse(Long courseId) {
        log.info("Publishing course with id: {}", courseId);
        
        var course = findCourseById(courseId);
        
        courseValidator.validateCourseStatus(course);
        
        var hasAllTypes = taskRepository.verifyTypeOfTasksByCourseId(
                courseId, 
                TaskType.values().length, 
                FormatUtil.getAllCodesFromEnum(TaskType.class)
        );
        courseValidator.validateHasAllTaskTypes(hasAllTypes);
        
        var tasks = taskRepository.findByCourseId(courseId);
        courseValidator.validateSequentialOrders(tasks);
        
        course.setStatus(CourseStatus.PUBLISHED);
        course.setPublishedAt(LocalDateTime.now());
        
        var publishedCourse = courseRepository.save(course);
        
        log.info("Course published successfully with id: {}", publishedCourse.getId());
        return publishedCourse;
    }

    @Transactional(readOnly = true)
    public List<InstructorCourseReportDTOInterface> findCoursesByInstructor(Long instructorId) {
        log.info("Finding courses report for instructor id: {}", instructorId);
        
        var instructor = findUserById(instructorId);
        validateInstructor(instructor);
        
        var reportData = courseRepository.listCurseReportByInstructor(instructorId);
        
        log.info("Found {} courses for instructor id: {}", 
                reportData != null ? reportData.size() : 0, instructorId);
        
        return reportData;
    }

    public Course findCourseById(Long courseId) {
        log.debug("Finding course by id: {}", courseId);
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.error("Course not found with id: {}", courseId);
                    return new ObjectNotFoundException(Course.class);
                });
    }

    public User findUserById(Long userId) {
        log.debug("Finding user by id: {}", userId);
        return userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("User not found with id: {}", userId);
                    return new ObjectNotFoundException(User.class);
                });
    }

    public void validateInstructor(User user) {
        if (!user.isInstructor()) {
            log.warn("User id {} is not an instructor", user.getId());
            throw new IllegalArgumentException("Não foi possível entregar o relatório, pois o usuário não é um Instrutor");
        }
    }
}
