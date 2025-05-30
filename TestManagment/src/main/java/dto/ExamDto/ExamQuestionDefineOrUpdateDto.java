package dto.ExamDto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;

@Builder
public record ExamQuestionDefineOrUpdateDto(
        @NotNull Long questionId,
        @NotNull @Positive(message = "point must be positive") Double point
) {
}
