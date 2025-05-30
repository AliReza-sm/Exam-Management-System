package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

@Builder
public record AnswerResponseDto(
        Long answerId,
        Long examQuestionId,
        String questionText,
        String studentAnswer,
        Double studentScore
) {
}
