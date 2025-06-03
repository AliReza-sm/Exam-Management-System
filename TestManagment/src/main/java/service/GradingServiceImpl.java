package service;

import dto.DtoForTakingAndGradingExam.*;
import entity.*;
import exception.InvalidInputException;
import exception.NotAllowedException;
import exception.ResourceNotFoundException;
import repository.AnswerRepository;
import repository.ExamRepository;
import repository.ExamSessionRepository;
import repository.StudentRepository;

import java.util.List;

public class GradingServiceImpl implements GradingService {

    private final ExamSessionRepository examSessionRepository;
    private final AnswerRepository answerRepository;
    private final ExamRepository examRepository;
    private final StudentRepository studentRepository;

    public GradingServiceImpl(ExamSessionRepository examSessionRepository,
                              AnswerRepository answerRepository,
                              ExamRepository examRepository,
                              StudentRepository studentRepository) {
        this.examSessionRepository = examSessionRepository;
        this.answerRepository = answerRepository;
        this.examRepository = examRepository;
        this.studentRepository = studentRepository;
    }

    @Override
    public void autoGradeExamSession(Long examSessionId) {
        try {
            examSessionRepository.startTransaction();
            ExamSession examSession = examSessionRepository.findById(examSessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam session not found"));
            if (examSession.getStatus() != ExamSessionStatus.SUBMITTED) {
                throw new NotAllowedException("exam session is not submitted");
            }

            for (Answer answer : examSession.getAnswers()) {
                ExamQuestion examQuestion = answer.getExamQuestion();
                Question question = examQuestion.getQuestion();
                if (question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
                    String studentAnswer = answer.getResponseText();
                    boolean isCorrect = multipleChoiceQuestion.getOptions().stream()
                            .anyMatch(option -> option.getText().equals(studentAnswer));
                    if (isCorrect) {
                        answer.setAwardedScore(examQuestion.getPoints());
                    } else {
                        answer.setAwardedScore(0.0);
                    }
                    answerRepository.update(answer);
                }
            }
            boolean allQuestionsAreMultipleChoice = examSession.getAnswers().stream()
                    .allMatch(answer -> answer.getExamQuestion().getQuestion()
                                                .getQuestionType() == QuestionType.MULTIPLE_CHOICE);

            if (allQuestionsAreMultipleChoice) {
                examSession.setStatus(ExamSessionStatus.GRADED);
            }
            calculateFinalScoreInternal(examSession);
            examSessionRepository.update(examSession);
            examSessionRepository.commitTransaction();
            examSessionRepository.commitTransaction();
        }catch (Exception e) {
            examSessionRepository.rollbackTransaction();
            throw new NotAllowedException(e.getMessage());
        }
    }

    private void calculateFinalScoreInternal(ExamSession examSession) {
        double totalAchievedScore = examSession.getAnswers().stream()
                .filter(answer -> answer.getAwardedScore() != null)
                .mapToDouble(Answer::getAwardedScore)
                .sum();
        examSession.setCalculatedScore(totalAchievedScore);
    }


    @Override
    public AnswerForGradingDto getNextDescriptiveAnswerForGrading(Long examId, Long teacherId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
        if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
            throw new NotAllowedException("teacher is not course teacher");
        }

        List<ExamSession> examSessions = examSessionRepository.findByExamAndStatus(exam, ExamSessionStatus.SUBMITTED);
        for (ExamSession examSession : examSessions) {
            for (Answer answer : examSession.getAnswers()) {
                if (answer.getExamQuestion().getQuestion().getQuestionType() == QuestionType.DESCRIPTIVE
                    && answer.getAwardedScore() == null) {
                    return new AnswerForGradingDto(
                            answer.getId(),
                            answer.getExamQuestion().getId(),
                            answer.getExamQuestion().getQuestion().getText(),
                            answer.getResponseText()
                    );
                }
            }
        }
        return null;
    }

    @Override
    public AnswerResponseDto GradeDescriptiveAnswer(Long teacherId, Long answerId, double score) {
        try {
            answerRepository.startTransaction();
            Answer answer = answerRepository.findById(answerId)
                    .orElseThrow(() -> new ResourceNotFoundException("answer not found"));
            ExamSession examSession = answer.getSession();
            Exam exam = examSession.getExam();
            Teacher courseTeacher = exam.getCourse().getTeacher();

            if (!courseTeacher.getId().equals(teacherId)) {
                throw new NotAllowedException("teacher is not the course teacher");
            }
            if (answer.getExamQuestion().getQuestion().getQuestionType() != QuestionType.DESCRIPTIVE) {
                throw new InvalidInputException("question should be descriptive");
            }
            if (score < 0 || score > answer.getExamQuestion().getPoints()) {
                throw new InvalidInputException("score should be between 0 and " + answer.getExamQuestion().getPoints());
            }

            answer.setAwardedScore(score);
            Answer updatedAnswer = answerRepository.update(answer);
            checkEndOfSessionGrading(examSession);
            answerRepository.commitTransaction();
            return mapToAnswerResponseDto(updatedAnswer);
        }catch (Exception e) {
            examSessionRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    private void checkEndOfSessionGrading(ExamSession examSession) {
        try {
            examSessionRepository.startTransaction();
            boolean allDescriptiveGraded = examSession.getAnswers().stream()
                    .filter(answer -> answer.getExamQuestion()
                                              .getQuestion().getQuestionType() == QuestionType.DESCRIPTIVE)
                    .allMatch(answer -> answer.getAwardedScore() != null);
            if (allDescriptiveGraded) {
                examSession.setStatus(ExamSessionStatus.GRADED);
                calculateFinalScoreInternal(examSession);
                examSessionRepository.update(examSession);
            }
            examSessionRepository.commitTransaction();
        }catch (Exception e) {
            examSessionRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    private AnswerResponseDto mapToAnswerResponseDto(Answer answer) {
        return new AnswerResponseDto(
                answer.getId(),
                answer.getExamQuestion().getId(),
                answer.getExamQuestion().getQuestion().getText(),
                answer.getResponseText(),
                answer.getAwardedScore()
        );
    }

    @Override
    public ExamSessionResultDto calculateFinalScore(Long examSessionId) {
        try {
            examSessionRepository.startTransaction();
            ExamSession examSession = examSessionRepository.findById(examSessionId)
                    .orElseThrow(() -> new ResourceNotFoundException("exam session not found"));
            boolean allQuestionsAreGraded = examSession.getAnswers()
                    .stream().allMatch(answer -> answer.getAwardedScore() != null);
            if (allQuestionsAreGraded) {
                examSession.setStatus(ExamSessionStatus.GRADED);
                ExamSession updatedExamSession = examSessionRepository.update(examSession);
                examSessionRepository.commitTransaction();
                return mapToExamSessionResultDto(updatedExamSession);
            } else {
                throw new InvalidInputException("all questions in this exam session is not graded");
            }
        }catch (Exception e) {
            examSessionRepository.rollbackTransaction();
            throw new InvalidInputException(e.getMessage());
        }
    }

    private ExamSessionResultDto mapToExamSessionResultDto(ExamSession examSession) {
        List<GradedAnswerDto> gradedAnswers = examSession.getAnswers()
                .stream().map(answer -> {
                    Question question = answer.getExamQuestion().getQuestion();
                    String correctResponseSummary = null;
                    if (question instanceof MultipleChoiceQuestion multipleChoiceQuestion) {
                        correctResponseSummary = multipleChoiceQuestion.getOptions().stream()
                                .filter(Option::isCorrect)
                                .map(Option::getText)
                                .findFirst().orElse("Correct option not clearly defined");
                    }
                    return new GradedAnswerDto(
                            question.getText(),
                            question.getQuestionType(),
                            answer.getResponseText(),
                            correctResponseSummary,
                            answer.getExamQuestion().getPoints(),
                            answer.getAwardedScore()
                    );
                }).toList();

        double totalPoint = examSession.getExam().getExamQuestions().stream()
                .mapToDouble(ExamQuestion::getPoints).sum();
        return new ExamSessionResultDto(
                examSession.getId(),
                examSession.getExam().getTitle(),
                examSession.getSubmissionTime(),
                totalPoint,
                examSession.getCalculatedScore(),
                examSession.getStatus(),
                gradedAnswers
        );
    }


    @Override
    public TeacherRecordOfAllAttemptsForExamDto getRecordOfAllAttemptsForExam(Long examId, Long teacherId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
        if (!exam.getCourse().getTeacher().getId().equals(teacherId)) {
            throw new NotAllowedException("teacher is not the course teacher");
        }

        List<ExamSession> examSessions = examSessionRepository.findByExam(exam);
        List<StudentAttemptExamDto> studentsAttemptExam = examSessions
                .stream().map(examSession -> new StudentAttemptExamDto(
                        examSession.getId(),
                        examSession.getStudent().getId(),
                        examSession.getStatus(),
                        examSession.getCalculatedScore(),
                        examSession.getSubmissionTime()
                )).toList();
        return new TeacherRecordOfAllAttemptsForExamDto(
                exam.getId(),
                exam.getTitle(),
                studentsAttemptExam
        );
    }

    @Override
    public List<AnswerForGradingDto> getDescriptiveAnswers(Long examSessionId) {
        ExamSession examSession = examSessionRepository.findById(examSessionId)
                .orElseThrow(() -> new ResourceNotFoundException("exam session not found"));
        return examSession.getAnswers().stream()
                .filter(answer -> answer.getExamQuestion().getQuestion().getQuestionType() == QuestionType.DESCRIPTIVE)
                .map(answer -> new AnswerForGradingDto(
                        answer.getId(),
                        answer.getExamQuestion().getId(),
                        answer.getExamQuestion().getQuestion().getText(),
                        answer.getResponseText()
                )).toList();
    }

    @Override
    public ExamSessionResultDto getStudentResult(Long studentId, Long examId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("student not found"));
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("exam not found"));
        ExamSession examSession = examSessionRepository.findByStudentAndExam(student, exam)
                .orElseThrow(() -> new ResourceNotFoundException("exam session not found"));

        if (examSession.getStatus() != ExamSessionStatus.GRADED) {
            throw new NotAllowedException("exam session is not graded so the exam result is not available");
        }
        return mapToExamSessionResultDto(examSession);
    }
}
