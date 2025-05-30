package dto.CourseDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record CourseCreationDto(
        @NotBlank String courseName,
        @NotNull LocalDate examDate,
        @NotNull Long teacherId,
        @NotNull Long termId
) {

}
