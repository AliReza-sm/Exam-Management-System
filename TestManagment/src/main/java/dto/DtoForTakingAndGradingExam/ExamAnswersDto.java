package dto.DtoForTakingAndGradingExam;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;
@Builder
public record ExamAnswersDto(
        @NotNull Long examSessionId,
        List<StudentAnswerDto> studentAnswers
) {
}
