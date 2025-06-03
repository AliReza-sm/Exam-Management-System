package dto.DtoForTakingAndGradingExam;

import entity.ExamSessionStatus;
import lombok.Builder;

import java.time.LocalDateTime;
@Builder
public record StudentAttemptExamDto(
        Long examSessionId,
        Long studentId,
        ExamSessionStatus examSessionStatus,
        Double point,
        LocalDateTime submittingTime
) {
    @Override
    public String toString() {
        return "StudentAttemptExamDto{" +
               "examSessionId=" + examSessionId +
               ", studentId=" + studentId +
               ", examSessionStatus=" + examSessionStatus +
               ", point=" + point +
               ", submittingTime=" + submittingTime +
               '}';
    }
}
