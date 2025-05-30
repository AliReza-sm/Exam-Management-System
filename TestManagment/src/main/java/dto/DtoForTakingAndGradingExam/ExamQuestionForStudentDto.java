package dto.DtoForTakingAndGradingExam;

import entity.QuestionType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
@Builder
@Setter
@Getter
public record ExamQuestionForStudentDto(
        Long examQuestionId,
        String title,
        String text,
        QuestionType questionType,
        Double points,
        List<OptionForStudentDto> options
) {
}
