package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

@Builder
public record AnswerForGradingDto(
        Long answerId,
        Long examQuestionId,
        String questionText,
        String studentAnswer
) {
    @Override
    public String toString() {
        return "AnswerForGradingDto{" +
               "answerId=" + answerId +
               ", examQuestionId=" + examQuestionId +
               ", questionText='" + questionText + '\'' +
               ", studentAnswer='" + studentAnswer + '\'' +
               '}';
    }
}
