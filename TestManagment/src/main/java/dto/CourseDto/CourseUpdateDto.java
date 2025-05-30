package dto.CourseDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record CourseUpdateDto(
        String courseName,
        LocalDate examDate,
        Long teacherId,
        Long termId
) {
}
