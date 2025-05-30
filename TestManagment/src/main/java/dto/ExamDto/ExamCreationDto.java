package dto.ExamDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.Set;
@Builder
public record ExamCreationDto(
        @NotBlank String title,
        String description,
        @NotNull LocalDateTime startTime,
        @NotNull LocalDateTime endTime,
        @NotNull Long courseId,
        Set<ExamQuestionDefineOrUpdateDto> questions
) {
}
