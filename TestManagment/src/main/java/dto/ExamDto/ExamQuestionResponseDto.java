package dto.ExamDto;

import dto.QuestionDto.OptionResponseDto;
import entity.Option;
import entity.QuestionType;
import lombok.Builder;

import java.util.List;
@Builder
public record ExamQuestionResponseDto(
        Long examQuestionId,
        Long questionId,
        String title,
        String text,
        QuestionType questionType,
        Double pointsInExam,
        List<OptionResponseDto> options
) {
}
