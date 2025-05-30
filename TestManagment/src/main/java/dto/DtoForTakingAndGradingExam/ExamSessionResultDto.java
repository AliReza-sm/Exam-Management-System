package dto.DtoForTakingAndGradingExam;

import entity.ExamSessionStatus;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
@Builder
public record ExamSessionResultDto(
        Long examSessionId,
        String examTitle,
        LocalDateTime submissionTime,
        Double totalPoint,
        Double studentPoint,
        ExamSessionStatus examSessionStatus,
        List<GradedAnswerDto> gradedAnswers
) {
}
