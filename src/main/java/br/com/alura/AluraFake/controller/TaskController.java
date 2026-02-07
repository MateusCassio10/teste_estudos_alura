package br.com.alura.AluraFake.controller;

import br.com.alura.AluraFake.domain.Task;
import br.com.alura.AluraFake.dto.task.request.CreateTaskRequest;
import br.com.alura.AluraFake.dto.task.response.TaskResponse;
import br.com.alura.AluraFake.mapper.TaskMapper;
import br.com.alura.AluraFake.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/task")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;

    @PostMapping("/new/opentext")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public TaskResponse createOpenTextTask(@Valid @RequestBody CreateTaskRequest request) {
        log.info("Creating open text task for course: {}", request.courseId());
        var task = taskService.createOpenTextTask(request);
        return taskMapper.toResponse(task);
    }

    @PostMapping("/new/singlechoice")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public TaskResponse createSingleChoiceTask(@Valid @RequestBody CreateTaskRequest request) {
        log.info("Creating single choice task for course: {}", request.courseId());
        var task = taskService.createSingleChoiceTask(request);
        return taskMapper.toResponse(task);
    }

    @PostMapping("/new/multiplechoice")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public TaskResponse createMultipleChoiceTask(@Valid @RequestBody CreateTaskRequest request) {
        log.info("Creating multiple choice task for course: {}", request.courseId());
        var task = taskService.createMultipleChoiceTask(request);
        return taskMapper.toResponse(task);
    }
}
