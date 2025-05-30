package service;

import dto.DtoForTakingAndGradingExam.ExamAnswersDto;
import dto.DtoForTakingAndGradingExam.ExamSessionResultDto;
import dto.DtoForTakingAndGradingExam.ExamStartingInfoForStudentDto;
import dto.DtoForTakingAndGradingExam.StudentAnswerDto;
import entity.ExamSession;

public interface ExamTakingService {
    ExamStartingInfoForStudentDto startExam(Long studentId, Long examId);
    void saveAnswer(Long studentId, Long examSessionId, StudentAnswerDto studentAnswerDto);
    ExamSessionResultDto submitExam(Long studentId, ExamAnswersDto examAnswersDto);
    ExamStartingInfoForStudentDto resumeExam(Long studentId, Long examId);
}
