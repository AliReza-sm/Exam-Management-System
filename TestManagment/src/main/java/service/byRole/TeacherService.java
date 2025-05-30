package service.byRole;

import dto.CourseDto.CourseResponseDto;
import dto.DtoForTakingAndGradingExam.AnswerForGradingDto;
import dto.DtoForTakingAndGradingExam.ExamSessionResultDto;
import dto.DtoForTakingAndGradingExam.TeacherRecordOfAllAttemptsForExamDto;
import dto.ExamDto.ExamCreationDto;
import dto.ExamDto.ExamResponseDto;
import dto.ExamDto.ExamShortResponseDto;
import dto.ExamDto.ExamUpdateDto;
import dto.QuestionDto.QuestionCreationDto;
import dto.QuestionDto.QuestionResponseDto;
import dto.UserDto.UserResponseDto;
import entity.Course;

import java.util.List;

public interface TeacherService {

    UserResponseDto getDetails(Long teacherId);
    List<CourseResponseDto> getCourses(Long teacherId);
    QuestionResponseDto createNewQuestion(Long teacherId, QuestionCreationDto questionCreationDto);
    QuestionResponseDto updateQuestion(Long teacherId, Long questionId, QuestionCreationDto questionCreationDto);
    void deleteQuestion(Long teacherId, Long questionId);
    List<QuestionResponseDto> listAuthoredQuestions(Long teacherId);
    List<QuestionResponseDto> viewCourseQuestionBank(Long teacherId, Long courseId);
    void addQuestionToCourseBank(Long teacherId, Long questionId, Long courseId);
    ExamResponseDto createNewExam(Long teacherId, ExamCreationDto examCreationDto);
    ExamResponseDto updateExamDetails(Long teacherId, Long examId, ExamUpdateDto updateDto);
    void deleteExam(Long teacherId, Long examId);
    ExamResponseDto addQuestionToExam(Long teacherId, Long examId, Long questionId, double score);
    ExamResponseDto updateQuestionScoreInExam(Long teacherId, Long examId, Long examQuestionId, double newScore);
    void removeQuestionFromExam(Long teacherId, Long examId, Long examQuestionId);
    List<ExamShortResponseDto> listExamsForCourse(Long teacherId, Long courseId);
    ExamResponseDto viewExamDetails(Long teacherId, Long examId);
    TeacherRecordOfAllAttemptsForExamDto getExamGradingOverview(Long teacherId, Long examId);
    List<AnswerForGradingDto> getDescriptiveAnswersForGrading(Long teacherId, Long examSessionId);
    void submitManualGrade(Long teacherId, Long answerId, double score);
    ExamSessionResultDto finalizeStudentExamGrading(Long teacherId, Long examSessionId);
    AnswerForGradingDto getNextDescriptiveAnswerForGrading(Long examId, Long teacherId);

}
