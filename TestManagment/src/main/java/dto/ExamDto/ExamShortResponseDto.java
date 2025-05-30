package dto.ExamDto;

import lombok.Builder;

import java.time.LocalDateTime;
@Builder
public record ExamShortResponseDto(
        Long id,
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String courseName,
        Double totalScore
) {
    @Override
    public String toString() {
        return "ExamShortResponseDto{" +
               "id=" + id +
               ", title='" + title + '\'' +
               ", description='" + description + '\'' +
               ", startTime=" + startTime +
               ", endTime=" + endTime +
               ", courseName='" + courseName + '\'' +
               ", totalScore=" + totalScore +
               '}';
    }
}
