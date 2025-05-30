package dto.QuestionDto;

import entity.QuestionType;
import lombok.Builder;

import java.util.List;
@Builder
public record QuestionResponseDto(
        Long id,
        String title,
        String text,
        QuestionType questionType,
        Long createdByTeacherId,
        Long courseBankId,
        List<OptionResponseDto> options
) {
    @Override
    public String toString() {
        return "QuestionResponseDto{" +
               "id=" + id +
               ", title='" + title + '\'' +
               ", text='" + text + '\'' +
               ", questionType=" + questionType +
               ", createdByTeacherId=" + createdByTeacherId +
               ", courseBankId=" + courseBankId +
               ", options=" + options +
               '}';
    }
}
