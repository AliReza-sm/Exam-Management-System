package dto.TermDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record TermUpdateDto(
        String name,
        LocalDate startDate,
        LocalDate endDate
) {
}
