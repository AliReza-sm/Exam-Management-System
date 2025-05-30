package repository;

import entity.Exam;
import entity.ExamQuestion;
import entity.Question;

import java.util.List;
import java.util.Optional;

public interface ExamQuestionRepository extends CrudRepository<ExamQuestion, Long> {
    Optional<ExamQuestion> findByExamAndQuestion(Exam exam, Question question);
    List<ExamQuestion> findByQuestion(Question question);
    List<ExamQuestion> findByExam(Exam exam);
}
