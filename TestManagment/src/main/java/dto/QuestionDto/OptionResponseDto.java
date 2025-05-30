package dto.QuestionDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record OptionResponseDto(
        Long id,
        String text,
        boolean isCorrect
) {
}
