package service;

import dto.QuestionDto.QuestionCreationDto;
import dto.QuestionDto.QuestionResponseDto;
import entity.Question;

import java.util.List;

public interface QuestionService {
    QuestionResponseDto createQuestion(Long teacherId, QuestionCreationDto questionCreationDto);
    QuestionResponseDto mapToQuestionResponseDto(Question question);
    QuestionResponseDto updateQuestion(Long questionId, QuestionCreationDto updateDto, Long requestingTeacherId);
    void deleteQuestion(Long questionId, Long requestingTeacherId);
    QuestionResponseDto getQuestionById(Long questionId);
    List<QuestionResponseDto> getQuestionsByTeacher(Long teacherId);
    List<QuestionResponseDto> getQuestionBankForCourse(Long courseId);
    List<QuestionResponseDto> getQuestionByTitle(String title);
    List<QuestionResponseDto> getQuestionByText(String Text);
    void addQuestionToCourseBank(Long questionId, Long courseId, Long requestingTeacherId);
    void removeQuestionFromCourseBank(Long questionId, Long courseId, Long requestingTeacherId);
}
