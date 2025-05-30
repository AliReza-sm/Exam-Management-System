package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

@Builder
public record AnswerForGradingDto(
        Long answerId,
        Long examQuestionId,
        String questionText,
        String studentAnswer
) {
}
