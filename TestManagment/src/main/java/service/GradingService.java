package service;

import dto.DtoForTakingAndGradingExam.AnswerForGradingDto;
import dto.DtoForTakingAndGradingExam.AnswerResponseDto;
import dto.DtoForTakingAndGradingExam.ExamSessionResultDto;
import dto.DtoForTakingAndGradingExam.TeacherRecordOfAllAttemptsForExamDto;

import java.util.List;

public interface GradingService {
    void autoGradeExamSession(Long examSessionId); // Grades all auto-gradable answers
    AnswerForGradingDto getNextDescriptiveAnswerForGrading(Long examId, Long teacherId); // For teacher's grading queue
    AnswerResponseDto GradeDescriptiveAnswer(Long teacherId, Long answerId, double score);
    ExamSessionResultDto calculateFinalScore(Long examSessionId); // After all grading is done
    TeacherRecordOfAllAttemptsForExamDto getRecordOfAllAttemptsForExam(Long examId, Long teacherId);
    List<AnswerForGradingDto> getDescriptiveAnswers(Long examSessionId); // For a teacher to see all descriptive for one student
    ExamSessionResultDto getStudentResult(Long studentId, Long examId);
}
