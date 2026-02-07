package br.com.alura.AluraFake.service;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.Task;
import br.com.alura.AluraFake.domain.enums.TaskType;
import br.com.alura.AluraFake.dto.task.request.CreateTaskRequest;
import br.com.alura.AluraFake.exception.ObjectNotFoundException;
import br.com.alura.AluraFake.mapper.TaskMapper;
import br.com.alura.AluraFake.repositories.CourseRepository;
import br.com.alura.AluraFake.repositories.TaskRepository;
import br.com.alura.AluraFake.validator.TaskValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final CourseRepository courseRepository;
    private final TaskValidator taskValidator;
    private final TaskMapper taskMapper;

    @Transactional
    public Task createOpenTextTask(CreateTaskRequest request) {
        log.info("Creating open text task for course id: {}", request.courseId());
        
        var course = validateCommonTaskRules(request);
        
        var task = taskMapper.toEntity(request, course, TaskType.OPEN_TEXT);
        var savedTask = taskRepository.save(task);
        
        log.info("Open text task created successfully with id: {}", savedTask.getId());
        return savedTask;
    }

    @Transactional
    public Task createSingleChoiceTask(CreateTaskRequest request) {
        log.info("Creating single choice task for course id: {}", request.courseId());
        
        var course = validateCommonTaskRules(request);
        taskValidator.validateSingleChoiceRules(request);
        
        var task = createTaskWithOptions(request, course, TaskType.SINGLE_CHOICE);
        var savedTask = taskRepository.save(task);
        
        log.info("Single choice task created successfully with id: {}", savedTask.getId());
        return savedTask;
    }

    @Transactional
    public Task createMultipleChoiceTask(CreateTaskRequest request) {
        log.info("Creating multiple choice task for course id: {}", request.courseId());
        
        var course = validateCommonTaskRules(request);
        taskValidator.validateMultipleChoiceRules(request);
        
        var task = createTaskWithOptions(request, course, TaskType.MULTIPLE_CHOICE);
        var savedTask = taskRepository.save(task);
        
        log.info("Multiple choice task created successfully with id: {}", savedTask.getId());
        return savedTask;
    }

    private Course validateCommonTaskRules(CreateTaskRequest request) {
        var course = findCourseById(request.courseId());
        
        taskValidator.validateCourseStatus(course);
        
        var isDuplicate = !taskRepository.findTaskAlreadyUtilizedByCourseId(
                request.statement(), request.courseId()).isEmpty();
        taskValidator.validateDuplicateStatement(isDuplicate);
        
        validateAndAdjustOrder(request.order(), request.courseId());
        
        return course;
    }
    
    private Task createTaskWithOptions(CreateTaskRequest request, Course course, TaskType taskType) {
        var task = taskMapper.toEntity(request, course, taskType);
        
        if (Objects.nonNull(request.options())) {
            var options = taskMapper.toTaskOptions(request.options());
            options.forEach(option -> option.setTask(task));
            task.setTaskOptions(options);
        }
        
        return task;
    }
    
    private void validateAndAdjustOrder(Integer orderNumber, Long courseId) {
        log.debug("Validating and adjusting order: {} for course id: {}", orderNumber, courseId);
        
        var existingTask = taskRepository.findByOrderAndCourseId(orderNumber, courseId);
        
        if (existingTask.isPresent()) {
            log.info("Order {} already exists, shifting tasks", orderNumber);
            taskRepository.updateOrder(orderNumber, courseId);
            return;
        }
        
        var noTasksFound = !taskRepository.existsAnyTaskByCourseId(courseId);
        if (noTasksFound) {
            taskValidator.validateFirstTaskOrder(orderNumber);
            return;
        }
        
        var nextOrderNumber = taskRepository.findLastTaskIdByCourse(courseId) + 1;
        taskValidator.validateOrderSequence(orderNumber, nextOrderNumber);
    }

    private Course findCourseById(Long courseId) {
        log.debug("Finding course by id: {}", courseId);
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    log.error("Course not found with id: {}", courseId);
                    return new ObjectNotFoundException(Course.class);
                });
    }
}
