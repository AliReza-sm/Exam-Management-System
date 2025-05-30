package dto.ExamDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDateTime;
@Builder
public record ExamUpdateDto(
        String title,
        String description,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
