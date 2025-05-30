package dto.QuestionDto;

import entity.QuestionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;

@Builder
public record QuestionCreationDto(
        @NotBlank String title,
        @NotBlank String text,
        @NotNull QuestionType type,
        Long courseBankId,
        List<OptionCreationDto> options
) {
}
