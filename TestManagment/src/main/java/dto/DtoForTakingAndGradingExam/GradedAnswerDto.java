package dto.DtoForTakingAndGradingExam;

import entity.QuestionType;
import lombok.Builder;

@Builder
public record GradedAnswerDto(
        String questionText,
        QuestionType questionType,
        String studentAnswer,
        String correctResponseSummary,
        Double questionPoint,
        Double studentPoint
) {
}
