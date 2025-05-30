package service;

import dto.ExamDto.ExamCreationDto;
import dto.ExamDto.ExamResponseDto;
import dto.ExamDto.ExamShortResponseDto;
import dto.ExamDto.ExamUpdateDto;

import java.util.List;

public interface ExamService {
    ExamResponseDto createExam(Long teacherId, ExamCreationDto examCreationDto);
    ExamResponseDto updateExamDetails(Long examId, ExamUpdateDto examUpdateDto, Long teacherId);
    void deleteExam(Long examId, Long teacherId);
    ExamResponseDto addQuestionToExam(Long examId, Long questionId, double score, Long teacherId);
    ExamResponseDto updateQuestionScoreInExam(Long examId, Long examQuestionId, double newScore, Long teacherId);
    void removeQuestionFromExam(Long examId, Long examQuestionId, Long teacherId);
    ExamResponseDto getExamDetailsForTeacher(Long examId, Long teacherId);
    List<ExamShortResponseDto> getExamsForCourseByTeacher(Long courseId, Long teacherId);
    List<ExamShortResponseDto> getEligibleExamsForStudent(Long studentId, Long courseId);
}
