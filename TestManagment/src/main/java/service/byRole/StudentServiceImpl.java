package service.byRole;

import dto.CourseDto.CourseResponseDto;
import dto.DtoForTakingAndGradingExam.ExamAnswersDto;
import dto.DtoForTakingAndGradingExam.ExamSessionResultDto;
import dto.DtoForTakingAndGradingExam.ExamStartingInfoForStudentDto;
import dto.DtoForTakingAndGradingExam.StudentAnswerDto;
import dto.ExamDto.ExamShortResponseDto;
import dto.UserDto.UserResponseDto;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import service.*;

import java.util.List;

public class StudentServiceImpl implements StudentService {

    private final UserService userService;
    private final CourseService courseService;
    private final ExamService examService;
    private final ExamTakingService examTakingService;
    private final GradingService gradingService;

    public StudentServiceImpl(UserService userService, CourseService courseService, ExamService examService, ExamTakingService examTakingService, GradingService gradingService) {
        this.userService = userService;
        this.courseService = courseService;
        this.examService = examService;
        this.examTakingService = examTakingService;
        this.gradingService = gradingService;
    }

    @Override
    public UserResponseDto getMyDetails(Long studentId) {
        return userService.getUserById(studentId);
    }

    @Override
    public List<CourseResponseDto> getMyEnrolledCourses(Long studentId) {
        return courseService.getCoursesForStudent(studentId);
    }

    @Override
    public List<ExamShortResponseDto> getMyEligibleExamsForCourse(Long studentId, Long courseId) {
        return examService.getEligibleExamsForStudent(studentId, courseId);
    }

    @Override
    public ExamStartingInfoForStudentDto startOrResumeExam(Long studentId, Long examId) {
        try {
            return examTakingService.resumeExam(studentId, examId);
        } catch (ResourceNotFoundException | NotAllowedException e) {
            return examTakingService.startExam(studentId, examId);
        }
    }

    @Override
    public void submitAnswerDuringExam(Long studentId, Long examSessionId, StudentAnswerDto studentAnswerDto) {
        examTakingService.saveAnswer(studentId, examSessionId, studentAnswerDto);
    }

    @Override
    public ExamSessionResultDto submitMyExam(Long studentId, ExamAnswersDto examAnswersDto) {
       return examTakingService.submitExam(studentId, examAnswersDto);
    }

    @Override
    public ExamSessionResultDto viewMyExamResult(Long studentId, Long examId) {
        return gradingService.getStudentResult(studentId, examId);
    }
}
