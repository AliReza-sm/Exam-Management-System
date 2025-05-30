package dto.DtoForTakingAndGradingExam;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record StudentAnswerDto(
        @NotNull Long examQuestionId,
        String answerText
) {
}
