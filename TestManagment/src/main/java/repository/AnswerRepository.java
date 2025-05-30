package repository;

import entity.Answer;
import entity.ExamQuestion;
import entity.ExamSession;

import java.util.List;
import java.util.Optional;

public interface AnswerRepository extends CrudRepository<Answer, Long> {
    Optional<Answer> findBySessionAndExamQuestion(ExamSession session, ExamQuestion examQuestion);
    List<Answer> findBySession(ExamSession session);
}
