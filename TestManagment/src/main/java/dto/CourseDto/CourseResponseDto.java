package dto.CourseDto;

import lombok.Builder;

import java.time.LocalDate;
import java.util.List;
@Builder
public record CourseResponseDto(
        Long id,
        String courseName,
        LocalDate examDate,
        Long teacherId,
        Long termId,
        List<Long> studentIds
) {
    @Override
    public String toString() {
        return "CourseResponseDto{" +
               "id=" + id +
               ", courseName='" + courseName + '\'' +
               ", examDate=" + examDate +
               ", teacherId=" + teacherId +
               ", termId=" + termId +
               ", studentIds=" + studentIds +
               '}';
    }
}
