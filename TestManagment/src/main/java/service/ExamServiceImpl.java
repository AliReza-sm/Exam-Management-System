package service;

import dto.ExamDto.*;
import dto.QuestionDto.OptionResponseDto;
import dto.QuestionDto.QuestionResponseDto;
import entity.*;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import repository.*;
import util.MyValidator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final QuestionRepository questionRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final QuestionService questionService;
    private final StudentRepository studentRepository;

    public ExamServiceImpl(ExamRepository examRepository,
                           TeacherRepository teacherRepository,
                           CourseRepository courseRepository,
                           QuestionRepository questionRepository,
                           ExamQuestionRepository examQuestionRepository,
                           QuestionService questionService,
                           StudentRepository studentRepository) {
        this.examRepository = examRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.questionRepository = questionRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.questionService = questionService;
        this.studentRepository = studentRepository;
    }


    @Override
    public ExamResponseDto createExam(Long teacherId, ExamCreationDto examCreationDto) {
        try {
            courseRepository.startTransaction();
            MyValidator.validate(examCreationDto);
            Teacher teacher = teacherRepository.findById(teacherId)
                    .orElseThrow(() -> new ResourceNotFoundException("teacher not found"));
            Course course = courseRepository.findById(examCreationDto.courseId())
                    .orElseThrow(() -> new ResourceNotFoundException("course not found"));

            if (!course.getTeacher().getId().equals(teacher.getId())) {
                throw new NotAllowedException("teacher is not for this curse");
            }
            if (examCreationDto.startTime().isAfter(examCreationDto.endTime())) {
                throw new InvalidInputException("start time must be before end time");
            }
            Exam exam = new Exam();
            exam.setTitle(examCreationDto.title());
            exam.setDescription(examCreationDto.description());
            exam.setStartTime(examCreationDto.startTime());
            exam.setEndTime(examCreationDto.endTime());
            course.addExam(exam);
            Exam savedExam = examRepository.save(exam);

            if (examCreationDto.questions() != null) {
                for (ExamQuestionDefineOrUpdateDto examQuestionDefineOrUpdateDto : examCreationDto.questions()) {
                    Question question = questionRepository.findById(examQuestionDefineOrUpdateDto.questionId())
                            .orElseThrow(() -> new ResourceNotFoundException("question not found"));
                    ExamQuestion examQuestion = new ExamQuestion();
                    examQuestion.setExam(savedExam);
                    examQuestion.setQuestion(question);
                    examQuestionRepository.save(examQuestion);
                    savedExam.getExamQuestions().add(examQuestion);
                }
            }
            examRepository.update(savedExam);
            courseRepository.commitTransaction();
            return mapToExamResponseDto(savedExam);
        } catch (Exception e) {
            courseRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    private ExamResponseDto mapToExamResponseDto(Exam exam) {
        List<ExamQuestionResponseDto> examQuestionResponses = exam.getExamQuestions()
                .stream().map(examQuestion -> {
                    Question question = examQuestion.getQuestion();
                    QuestionResponseDto questionResponseDto = questionService.mapToQuestionResponseDto(question);
                    List<OptionResponseDto> options = questionResponseDto.options();
                    return new ExamQuestionResponseDto(
                            examQuestion.getId(),
                            question.getId(),
                            question.getTitle(),
                            question.getText(),
                            question.getQuestionType(),
                            examQuestion.getPoints(),
                            options
                    );
                }).toList();
        Double totalPoint = exam.getExamQuestions().stream().mapToDouble(ExamQuestion::getPoints).sum();
        return new ExamResponseDto(
                exam.getId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getCourse().getId(),
                totalPoint,
                examQuestionResponses
        );
    }

    @Override
    public ExamResponseDto updateExamDetails(Long examId, ExamUpdateDto examUpdateDto, Long teacherId) {
        try {
            examRepository.startTransaction();
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
            if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not for this curse");
            }

            if (examUpdateDto.title() != null) {
                exam.setTitle(examUpdateDto.title());
            }
            if (examUpdateDto.description() != null) {
                exam.setDescription(examUpdateDto.description());
            }

            if (examUpdateDto.startTime().isAfter(examUpdateDto.endTime())) {
                throw new InvalidInputException("start time must be before end time");
            }

            if (examUpdateDto.startTime() != null) {
                exam.setStartTime(examUpdateDto.startTime());
            }
            if (examUpdateDto.endTime() != null) {
                exam.setEndTime(examUpdateDto.endTime());
            }

            Exam updatedExam = examRepository.update(exam);
            examRepository.commitTransaction();
            return mapToExamResponseDto(updatedExam);
        } catch (Exception e) {
            examRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public void deleteExam(Long examId, Long teacherId) {
        try {
            examRepository.startTransaction();
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
            if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not for this curse");
            }
            examRepository.delete(exam);
            examRepository.commitTransaction();
        } catch (Exception e) {
            examRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public ExamResponseDto addQuestionToExam(Long examId, Long questionId, double score, Long teacherId) {
        try {
            examRepository.startTransaction();
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
            Question question = questionRepository.findById(questionId)
                    .orElseThrow(() -> new ResourceNotFoundException("question not found"));

            if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not for this curse");
            }
            if (examQuestionRepository.findByExamAndQuestion(exam, question).isPresent()) {
                throw new InvalidInputException("question already exists");
            }
            if (score <= 0) {
                throw new InvalidInputException("score must be greater than 0");
            }

            ExamQuestion examQuestion = new ExamQuestion();
            examQuestion.setExam(exam);
            examQuestion.setQuestion(question);
            examQuestion.setPoints(score);
            examQuestionRepository.save(examQuestion);
            exam.addExamQuestion(examQuestion);
            examRepository.update(exam);
            examRepository.commitTransaction();
            return mapToExamResponseDto(exam);
        } catch (Exception e) {
            examRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public ExamResponseDto updateQuestionScoreInExam(Long examId, Long examQuestionId, double newScore, Long teacherId) {
        try {
            examRepository.startTransaction();
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
            ExamQuestion examQuestion = examQuestionRepository.findById(examQuestionId)
                    .orElseThrow(() -> new ResourceNotFoundException("question not found"));

            if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not for this curse");
            }
            if (!examQuestion.getExam().getId().equals(examId)) {
                throw new InvalidInputException("exam Question does not belong to this exam");
            }
            if (newScore <= 0) {
                throw new InvalidInputException("score must be greater than 0");
            }

            examQuestion.setPoints(newScore);
            examQuestionRepository.update(examQuestion);
            examRepository.commitTransaction();
            return mapToExamResponseDto(exam);
        }catch (Exception e){
            examRepository.rollbackTransaction();
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override
    public void removeQuestionFromExam(Long examId, Long examQuestionId, Long teacherId) {
        try {
            examRepository.startTransaction();
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
            ExamQuestion examQuestion = examQuestionRepository.findById(examQuestionId)
                    .orElseThrow(() -> new ResourceNotFoundException("question not found"));

            if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not for this curse");
            }
            if (!examQuestion.getExam().getId().equals(examId)) {
                throw new InvalidInputException("exam Question does not belong to this exam");
            }

            exam.removeExamQuestion(examQuestion);
            examQuestionRepository.delete(examQuestion);
            examRepository.update(exam);
            examRepository.commitTransaction();
        }catch (Exception e){
            examRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    @Override
    public ExamResponseDto getExamDetailsForTeacher(Long examId, Long teacherId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
        if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
            throw new NotAllowedException("teacher is not for this curse");
        }
        return mapToExamResponseDto(exam);
    }

    @Override
    public List<ExamShortResponseDto> getExamsForCourseByTeacher(Long courseId, Long teacherId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course not found"));
        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new NotAllowedException("teacher is not for this curse");
        }
        return examRepository.findByCourse(course).stream()
                .map(this::mapToShortExamResponseDto)
                .collect(Collectors.toList());
    }

    private ExamShortResponseDto mapToShortExamResponseDto(Exam exam) {
        double totalPoint = exam.getExamQuestions().stream().mapToDouble(ExamQuestion::getPoints).sum();
        return new ExamShortResponseDto(
                exam.getId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getStartTime(),
                exam.getEndTime(),
                exam.getCourse().getCourseName(),
                totalPoint
        );
    }

    @Override
    public List<ExamShortResponseDto> getEligibleExamsForStudent(Long studentId, Long courseId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("student not found"));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("course not found"));

        if (!course.getStudents().contains(student)) {
            throw new NotAllowedException("student is not in this course");
        }
        return examRepository.findByCourseAndEndTimeAfter(course, LocalDateTime.now())
                .stream().map(this::mapToShortExamResponseDto)
                .collect(Collectors.toList());
    }
}
