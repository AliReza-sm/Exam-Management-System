package service;

import dto.DtoForTakingAndGradingExam.*;
import entity.*;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import repository.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ExamTakingServiceImpl implements ExamTakingService {
    private final StudentRepository studentRepository;
    private final ExamRepository examRepository;
    private final ExamSessionRepository examSessionRepository;
    private final ExamQuestionRepository examQuestionRepository;
    private final AnswerRepository answerRepository;
    private final GradingService gradingService;

    public ExamTakingServiceImpl(StudentRepository studentRepository,
                                 ExamRepository examRepository,
                                 ExamSessionRepository examSessionRepository,
                                 ExamQuestionRepository examQuestionRepository,
                                 AnswerRepository answerRepository,
                                 GradingService gradingService) {
        this.studentRepository = studentRepository;
        this.examRepository = examRepository;
        this.examSessionRepository = examSessionRepository;
        this.examQuestionRepository = examQuestionRepository;
        this.answerRepository = answerRepository;
        this.gradingService = gradingService;
    }

    @Override
    public ExamStartingInfoForStudentDto startExam(Long studentId, Long examId) {
        try {
            examRepository.startTransaction();
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

            if (LocalDateTime.now().isBefore(exam.getStartTime())) {
                throw new NotAllowedException("exam not start yet");
            }
            if (LocalDateTime.now().isAfter(exam.getEndTime())) {
                throw new NotAllowedException("exam has already finished");
            }

            Optional<ExamSession> existingExamSession = examSessionRepository.findByStudentAndExam(student, exam);
            if (existingExamSession.isPresent()) {
                ExamSession examSession = existingExamSession.get();
                if (examSession.getStatus() == ExamSessionStatus.SUBMITTED || examSession.getStatus() == ExamSessionStatus.GRADED) {
                    throw new NotAllowedException("exam has already finished");
                }
                if (examSession.getStatus() == ExamSessionStatus.IN_PROGRESS) {
                    return mapToExamStartingInfoForStudentDto(examSession);
                }
            }
            ExamSession examSession = existingExamSession.orElseGet(() -> {
                ExamSession newExamSession = new ExamSession();
                newExamSession.setStudent(student);
                newExamSession.setExam(exam);
                return newExamSession;
            });

            examSession.setAttemptStartTime(LocalDateTime.now());
            examSession.setStatus(ExamSessionStatus.IN_PROGRESS);
            ExamSession savedExamSession = examSessionRepository.save(examSession);
            studentRepository.commitTransaction();
            examRepository.commitTransaction();
            return mapToExamStartingInfoForStudentDto(savedExamSession);
        } catch (Exception e) {
            examRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    private ExamStartingInfoForStudentDto mapToExamStartingInfoForStudentDto(ExamSession examSession) {
        Exam exam = examSession.getExam();
        List<ExamQuestionForStudentDto> examQuestionForStudent = exam.getExamQuestions()
                .stream().map(examQuestion -> {
                    Question question = examQuestion.getQuestion();
                    List<OptionForStudentDto> optionsForStudent = new ArrayList<>();
                    if (question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
                        optionsForStudent = multipleChoiceQuestion.getOptions()
                                .stream().map(option ->
                                        new OptionForStudentDto(option.getId(),
                                                option.getText())).toList();
                    }
                    return new ExamQuestionForStudentDto(
                            examQuestion.getId(),
                            question.getTitle(),
                            question.getText(),
                            question.getQuestionType(),
                            examQuestion.getPoints(),
                            optionsForStudent
                    );
                }).toList();
        return new ExamStartingInfoForStudentDto(
                examSession.getId(),
                exam.getId(),
                exam.getTitle(),
                exam.getEndTime(),
                examQuestionForStudent
        );
    }

    @Override
    public void saveAnswer(Long studentId, Long examSessionId, StudentAnswerDto studentAnswerDto) {
        try {
            examSessionRepository.startTransaction();
            ExamSession examSession = examSessionRepository.findById(examSessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("Exam session not found"));
            if (!examSession.getStudent().getId().equals(studentId)) {
                throw new NotAllowedException("student is not the owner of this exam session");
            }
            if (examSession.getStatus() != ExamSessionStatus.IN_PROGRESS) {
                throw new NotAllowedException("exam is not in progress so the answer cannot be saved");
            }
            if (LocalDateTime.now().isAfter(examSession.getExam().getEndTime())) {
                throw new NotAllowedException("exam has already finished");
            }
            ExamQuestion examQuestion = examQuestionRepository.findById(studentAnswerDto.examQuestionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exam question not found"));
            if (!examQuestion.getExam().getId().equals(examSession.getExam().getId())) {
                throw new InvalidInputException("this exam session doesnt have this question");
            }

            Answer answer = answerRepository.findBySessionAndExamQuestion(examSession, examQuestion)
                    .orElseGet(() -> {
                        Answer newAnswer = new Answer();
                        newAnswer.setSession(examSession);
                        newAnswer.setExamQuestion(examQuestion);
                        examSession.addAnswer(newAnswer);
                        return newAnswer;
                    });

            answer.setResponseText(studentAnswerDto.answerText());
            answerRepository.save(answer);
            examSessionRepository.commitTransaction();
        } catch (Exception e) {
            examRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public ExamSessionResultDto submitExam(Long studentId, ExamAnswersDto examAnswersDto) {
        try {
            examSessionRepository.startTransaction();
            ExamSession examSession = examSessionRepository.findById(examAnswersDto.examSessionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exam session not found"));
            if (!examSession.getStudent().getId().equals(studentId)) {
                throw new NotAllowedException("student is not the owner of this exam session");
            }
            if (examSession.getStatus() != ExamSessionStatus.IN_PROGRESS) {
                throw new NotAllowedException("exam is not in progress so the answer cannot be submitted");
            }

            examAnswersDto.studentAnswers().forEach(studentAnswerDto -> {
                saveAnswer(studentId,
                        examSession.getId(),
                        studentAnswerDto);
            });
            examSession.setSubmissionTime(LocalDateTime.now());
            examSession.setStatus(ExamSessionStatus.SUBMITTED);
            gradingService.autoGradeExamSession(examSession.getId());
            return gradingService.calculateFinalScore(examSession.getId());
        } catch (Exception e) {
            examSessionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    @Override
    public ExamStartingInfoForStudentDto resumeExam(Long studentId, Long examId) {
        try {
            studentRepository.startTransaction();
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            Exam exam = examRepository.findById(examId)
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
            ExamSession examSession = examSessionRepository.findByStudentAndExam(student, exam)
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
            if (examSession.getStatus() != ExamSessionStatus.IN_PROGRESS) {
                throw new NotAllowedException("exam session is not in progress");
            }
            if (LocalDateTime.now().isAfter(exam.getEndTime())) {
                List<StudentAnswerDto> studentAnswers = examSession.getAnswers()
                        .stream().map(answer -> new StudentAnswerDto(answer.getExamQuestion().getId(), answer.getResponseText()))
                        .toList();
                submitExam(studentId,
                        new ExamAnswersDto(examSession.getId(), studentAnswers));
                throw new NotAllowedException("Exam time has ended");
            }
            studentRepository.rollbackTransaction();
            return mapToExamStartingInfoForStudentDto(examSession);
        }catch (Exception e) {
            studentRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }
}

