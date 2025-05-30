package service.byRole;

import dto.CourseDto.CourseResponseDto;
import dto.DtoForTakingAndGradingExam.ExamAnswersDto;
import dto.DtoForTakingAndGradingExam.ExamSessionResultDto;
import dto.DtoForTakingAndGradingExam.ExamStartingInfoForStudentDto;
import dto.DtoForTakingAndGradingExam.StudentAnswerDto;
import dto.ExamDto.ExamShortResponseDto;
import dto.UserDto.UserResponseDto;

import java.util.List;

public interface StudentService {
    UserResponseDto getMyDetails(Long studentId);
    List<CourseResponseDto> getMyEnrolledCourses(Long studentId);
    List<ExamShortResponseDto> getMyEligibleExamsForCourse(Long studentId, Long courseId);
    ExamStartingInfoForStudentDto startOrResumeExam(Long studentId, Long examId);
    void submitAnswerDuringExam(Long studentId, Long examSessionId, StudentAnswerDto studentAnswerDto);
    ExamSessionResultDto submitMyExam(Long studentId, ExamAnswersDto examAnswersDto);
    ExamSessionResultDto viewMyExamResult(Long studentId, Long examId);
}
