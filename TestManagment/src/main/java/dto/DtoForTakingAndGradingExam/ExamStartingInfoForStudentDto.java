package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
@Builder
public record ExamStartingInfoForStudentDto(
        Long examSessionId,
        Long examId,
        String examTitle,
        LocalDateTime examEndTime,
        List<ExamQuestionForStudentDto> examQuestions
) {
}
