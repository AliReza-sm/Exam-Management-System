package dto.ExamDto;

import dto.QuestionDto.OptionResponseDto;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
@Builder
public record ExamResponseDto(
        Long id,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Long courseId,
        Double totalScore,
        List<ExamQuestionResponseDto> questions
) {
    @Override
    public String toString() {
        return "ExamResponseDto{" +
               "id=" + id +
               ", title='" + title + '\'' +
               ", description='" + description + '\'' +
               ", startTime=" + startTime +
               ", endTime=" + endTime +
               ", courseId=" + courseId +
               ", totalScore=" + totalScore +
               ", questions=" + questions +
               '}';
    }
}
