package dto.QuestionDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record OptionCreationDto(
        @NotBlank String text,
        boolean isCorrect
) {
}
