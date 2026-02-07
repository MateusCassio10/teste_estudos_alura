package br.com.alura.AluraFake.validator;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.Task;
import br.com.alura.AluraFake.domain.User;
import br.com.alura.AluraFake.domain.enums.CourseStatus;
import br.com.alura.AluraFake.exception.DataIntegrityException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class CourseValidator {

    public void validateCourseStatus(Course course) {
        if (!course.getStatus().equals(CourseStatus.BUILDING)) {
            log.warn("Cannot publish course {} with status: {}", course.getId(), course.getStatus());
            throw new DataIntegrityException("Não é possível publicar um curso que não está com o status: Building");
        }
    }

    public void validateHasAllTaskTypes(boolean hasAllTypes) {
        if (!hasAllTypes) {
            log.warn("Course does not have all task types");
            throw new DataIntegrityException("Não é possível publicar um curso que não possua todos os tipos de tarefas!");
        }
    }

    public void validateSequentialOrders(List<Task> tasks) {
        log.debug("Validating sequential orders");
        
        var orders = tasks.stream()
                .map(Task::getOrder)
                .sorted()
                .toList();

        int expectedOrder = 1;
        for (var order : orders) {
            if (order != expectedOrder) {
                log.warn("Non-sequential orders found");
                throw new DataIntegrityException("A sequência de atividades não é contínua!");
            }
            expectedOrder++;
        }
    }
    
    public void validateInstructor(User user) {
        if (!user.isInstructor()) {
            log.warn("User id {} is not an instructor", user.getId());
            throw new IllegalArgumentException("Não foi possível entregar o relatório, pois o usuário não é um Instrutor");
        }
    }
}
