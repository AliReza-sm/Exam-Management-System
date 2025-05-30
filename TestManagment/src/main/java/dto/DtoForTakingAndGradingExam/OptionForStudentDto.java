package dto.DtoForTakingAndGradingExam;

import lombok.Builder;

@Builder
public record OptionForStudentDto(
        Long id,
        String text
) {
}
