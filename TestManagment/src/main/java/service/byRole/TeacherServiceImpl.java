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
import entity.ExamSession;
import exception.NotAllowedException;
import service.*;

import java.util.List;

public class TeacherServiceImpl implements TeacherService{

private final UserService userService;
private final CourseService courseService;
private final QuestionService questionService;
private final ExamService examService;
private final GradingService gradingService;

    public TeacherServiceImpl(UserService userService, CourseService courseService, QuestionService questionService, ExamService examService, GradingService gradingService) {
        this.userService = userService;
        this.courseService = courseService;
        this.questionService = questionService;
        this.examService = examService;
        this.gradingService = gradingService;
    }

    @Override
    public UserResponseDto getDetails(Long teacherId) {
        return userService.getUserById(teacherId);
    }

    @Override
    public List<CourseResponseDto> getCourses(Long teacherId) {
        return courseService.getCoursesByTeacher(teacherId);
    }

    @Override
    public QuestionResponseDto createNewQuestion(Long teacherId, QuestionCreationDto questionCreationDto) {
        return questionService.createQuestion(teacherId, questionCreationDto);
    }

    @Override
    public QuestionResponseDto updateQuestion(Long teacherId, Long questionId, QuestionCreationDto questionCreationDto) {
        return questionService.updateQuestion(questionId, questionCreationDto, teacherId);
    }

    @Override
    public void deleteQuestion(Long teacherId, Long questionId) {
        questionService.deleteQuestion(teacherId, questionId);
    }

    @Override
    public List<QuestionResponseDto> listAuthoredQuestions(Long teacherId) {
        return questionService.getQuestionsByTeacher(teacherId);
    }

    @Override
    public List<QuestionResponseDto> viewCourseQuestionBank(Long teacherId, Long courseId) {
        CourseResponseDto course = courseService.getCourseById(courseId);
        if (!course.teacherId().equals(teacherId)) {
            throw new NotAllowedException("teacher is different from course teacher");
        }
        return questionService.getQuestionBankForCourse(courseId);
    }

    @Override
    public void addQuestionToCourseBank(Long teacherId, Long questionId, Long courseId) {
        questionService.addQuestionToCourseBank(questionId, courseId, teacherId);
    }

    @Override
    public ExamResponseDto createNewExam(Long teacherId, ExamCreationDto examCreationDto) {
        return examService.createExam(teacherId, examCreationDto);
    }

    @Override
    public ExamResponseDto updateExamDetails(Long teacherId, Long examId, ExamUpdateDto updateDto) {
        return examService.updateExamDetails(examId, updateDto, teacherId);
    }

    @Override
    public void deleteExam(Long teacherId, Long examId) {
        examService.deleteExam(examId, teacherId);
    }

    @Override
    public ExamResponseDto addQuestionToExam(Long teacherId, Long examId, Long questionId, double score) {
        return examService.addQuestionToExam(examId, questionId, score, teacherId);
    }

    @Override
    public ExamResponseDto updateQuestionScoreInExam(Long teacherId, Long examId, Long examQuestionId, double newScore) {
        return examService.updateQuestionScoreInExam(examId, examQuestionId, newScore, teacherId);
    }

    @Override
    public void removeQuestionFromExam(Long teacherId, Long examId, Long examQuestionId) {
        examService.removeQuestionFromExam(examId, examQuestionId, teacherId);
    }

    @Override
    public List<ExamShortResponseDto> listExamsForCourse(Long teacherId, Long courseId) {
        return examService.getExamsForCourseByTeacher(courseId, teacherId);
    }

    @Override
    public ExamResponseDto viewExamDetails(Long teacherId, Long examId) {
        return examService.getExamDetailsForTeacher(examId, teacherId);
    }

    @Override
    public TeacherRecordOfAllAttemptsForExamDto getExamGradingOverview(Long teacherId, Long examId) {
        return gradingService.getRecordOfAllAttemptsForExam(examId, teacherId);
    }

    @Override
    public List<AnswerForGradingDto> getDescriptiveAnswersForGrading(Long teacherId, Long examSessionId) {
        return gradingService.getDescriptiveAnswers(examSessionId);
    }

    @Override
    public void submitManualGrade(Long teacherId, Long answerId, double score) {
        gradingService.GradeDescriptiveAnswer(teacherId, answerId, score);
    }

    @Override
    public ExamSessionResultDto finalizeStudentExamGrading(Long teacherId, Long examSessionId) {
        return gradingService.calculateFinalScore(examSessionId);
    }

    @Override
    public AnswerForGradingDto getNextDescriptiveAnswerForGrading(Long examId, Long teacherId) {
        return gradingService.getNextDescriptiveAnswerForGrading(examId, teacherId);
    }
}
