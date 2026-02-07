package br.com.alura.AluraFake.mapper;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.Task;
import br.com.alura.AluraFake.domain.TaskOption;
import br.com.alura.AluraFake.domain.enums.TaskType;
import br.com.alura.AluraFake.dto.task.request.CreateTaskRequest;
import br.com.alura.AluraFake.dto.task.request.TaskOptionRequest;
import br.com.alura.AluraFake.dto.task.response.TaskOptionResponse;
import br.com.alura.AluraFake.dto.task.response.TaskResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = {CourseMapper.class})
public interface TaskMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "statement", source = "request.statement")
    @Mapping(target = "order", source = "request.order")
    @Mapping(target = "course", source = "course")
    @Mapping(target = "type", source = "taskType", qualifiedByName = "taskTypeToCode")
    @Mapping(target = "taskOptions", ignore = true)
    Task toEntity(CreateTaskRequest request, Course course, TaskType taskType);

    @Mapping(target = "options", source = "taskOptions")
    TaskResponse toResponse(Task task);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "alternative", source = "option")
    @Mapping(target = "correct", source = "isCorrect")
    @Mapping(target = "task", ignore = true)
    TaskOption toTaskOption(TaskOptionRequest request);

    @Mapping(target = "option", source = "alternative")
    @Mapping(target = "isCorrect", source = "correct")
    TaskOptionResponse toTaskOptionResponse(TaskOption taskOption);

    List<TaskOption> toTaskOptions(List<TaskOptionRequest> requests);

    List<TaskOptionResponse> toTaskOptionResponses(List<TaskOption> taskOptions);

    @Named("taskTypeToCode")
    default Integer taskTypeToCode(TaskType taskType) {
        return taskType != null ? taskType.getCode() : null;
    }
}
