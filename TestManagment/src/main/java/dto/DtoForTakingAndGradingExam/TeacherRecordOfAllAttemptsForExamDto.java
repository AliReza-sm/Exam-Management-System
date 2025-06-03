package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

import java.util.List;
@Builder
public record TeacherRecordOfAllAttemptsForExamDto(
        Long examId,
        String examTitle,
        List<StudentAttemptExamDto> studentAttempts
) {
    @Override
    public String toString() {
        return "TeacherRecordOfAllAttemptsForExamDto{" +
               "examId=" + examId +
               ", examTitle='" + examTitle + '\'' +
               ", studentAttempts=" + studentAttempts +
               '}';
    }
}
