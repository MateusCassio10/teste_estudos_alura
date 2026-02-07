package br.com.alura.AluraFake.validator;

import br.com.alura.AluraFake.domain.Course;
import br.com.alura.AluraFake.domain.enums.CourseStatus;
import br.com.alura.AluraFake.dto.task.request.CreateTaskRequest;
import br.com.alura.AluraFake.dto.task.request.TaskOptionRequest;
import br.com.alura.AluraFake.exception.DataIntegrityException;
import br.com.alura.AluraFake.util.Constants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Slf4j
@Component
public class TaskValidator {

    public void validateCourseStatus(Course course) {
        log.debug("Validating course status for course id: {}", course.getId());
        if (!course.getStatus().equals(CourseStatus.BUILDING)) {
            log.warn("Attempt to add task to course with status: {}", course.getStatus());
            throw new DataIntegrityException("Não foi possível adicionar a tarefa pois o status do Curso não está BUILDING");
        }
    }

    public void validateDuplicateStatement(boolean isDuplicate) {
        log.debug("Validating duplicate statement");
        if (isDuplicate) {
            log.warn("Duplicate statement found");
            throw new DataIntegrityException("Já existe uma Tarefa com esse enunciado!");
        }
    }

    public void validateSingleChoiceRules(CreateTaskRequest request) {
        log.debug("Validating single choice rules");
        validateOptionsCount(request.options(), Constants.MINIMUM_OPTIONS_SINGLE_CHOICE);
        validateExactlyOneCorrectOption(request.options());
        validateNoDuplicateOptions(request);
    }

    public void validateMultipleChoiceRules(CreateTaskRequest request) {
        log.debug("Validating multiple choice rules");
        validateOptionsCount(request.options(), Constants.MINIMUM_OPTIONS_MULTIPLE_CHOICE);
        validateAtLeastTwoCorrectOptions(request.options());
        validateAtLeastOneIncorrectOption(request.options());
        validateNoDuplicateOptions(request);
    }

    private void validateOptionsCount(List<TaskOptionRequest> options, int minOptions) {
        if (Objects.isNull(options) || options.size() < minOptions || options.size() > Constants.MAXIMUM_OPTIONS) {
            log.warn("Invalid options count: {}", options != null ? options.size() : 0);
            throw new DataIntegrityException("Adicione de %d a %d alternativas.".formatted(minOptions, Constants.MAXIMUM_OPTIONS));
        }
    }

    private void validateExactlyOneCorrectOption(List<TaskOptionRequest> options) {
        var correctCount = options.stream()
                .filter(TaskOptionRequest::isCorrect)
                .count();

        if (correctCount == 0) {
            log.warn("No correct option found");
            throw new DataIntegrityException("Pelo menos uma alternativa precisa ser marcada!");
        }

        if (correctCount > Constants.MAXIMUM_CHOICES_ALLOWED_SINGLE_CHOICE) {
            log.warn("More than one correct option found: {}", correctCount);
            throw new DataIntegrityException("Assine apenas uma opção como correta.");
        }
    }

    private void validateAtLeastTwoCorrectOptions(List<TaskOptionRequest> options) {
        var correctCount = options.stream()
                .filter(TaskOptionRequest::isCorrect)
                .count();

        if (correctCount < Constants.MINIMUM_CHOICES_ALLOWED_MULTIPLE_CHOICE) {
            log.warn("Less than two correct options found: {}", correctCount);
            throw new DataIntegrityException("Assine duas ou mais alternativas");
        }
    }

    private void validateAtLeastOneIncorrectOption(List<TaskOptionRequest> options) {
        var hasIncorrect = options.stream()
                .anyMatch(option -> !option.isCorrect());

        if (!hasIncorrect) {
            log.warn("No incorrect option found");
            throw new DataIntegrityException("Pelo menos uma alternativa precisa ser Incorreta!");
        }
    }

    private void validateNoDuplicateOptions(CreateTaskRequest request) {
        log.debug("Validating no duplicate options");
        var seen = new HashSet<String>();
        var statementLower = request.statement().toLowerCase();

        for (var option : request.options()) {
            var optionLower = option.option().toLowerCase();

            if (optionLower.equals(statementLower)) {
                log.warn("Option equals statement");
                throw new DataIntegrityException("As alternativas não podem ser iguais ao enunciado da questão!");
            }

            if (!seen.add(optionLower)) {
                log.warn("Duplicate option found: {}", option.option());
                throw new DataIntegrityException("Não é possível inserir alternativas iguais!");
            }
        }
    }

    public void validateFirstTaskOrder(Integer orderNumber) {
        if (!orderNumber.equals(Constants.INITIAL_ORDER)) {
            log.warn("First task must start with order {}", Constants.INITIAL_ORDER);
            throw new DataIntegrityException("A ordem deve começar do número %d!".formatted(Constants.INITIAL_ORDER));
        }
    }

    public void validateOrderSequence(Integer orderNumber, long expectedOrder) {
        if (expectedOrder != orderNumber) {
            log.warn("Invalid order sequence. Expected: {}, Got: {}", expectedOrder, orderNumber);
            throw new DataIntegrityException("Não é permitido adicionar uma atividade com ordem %d pois ainda não existem atividades com ordens %d!".formatted(orderNumber, expectedOrder));
        }
    }
}
