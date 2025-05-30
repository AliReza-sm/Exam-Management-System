package repository;

import entity.Exam;
import entity.ExamQuestion;
import entity.Question;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class ExamQuestionRepositoryImpl extends CrudRepositoryImpl<ExamQuestion, Long> implements ExamQuestionRepository {

    public ExamQuestionRepositoryImpl(EntityManager entityManager) {
        super(ExamQuestion.class);
        this.entityManager = entityManager;
    }


    @Override
    public Optional<ExamQuestion> findByExamAndQuestion(Exam exam, Question question) {
        try {
            TypedQuery<ExamQuestion> query = entityManager.createQuery(
                    "select eq from ExamQuestion eq where eq.exam = :exam and eq.question = :question", ExamQuestion.class);
            query.setParameter("exam", exam);
            query.setParameter("question", question);
            return Optional.ofNullable(query.getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Exam Question not found");
        }
    }

    @Override
    public List<ExamQuestion> findByQuestion(Question question) {
        try {
            TypedQuery<ExamQuestion> query = entityManager.createQuery(
                    "select eq from ExamQuestion eq where eq.question = :question", ExamQuestion.class);
            query.setParameter("question", question);
            return query.getResultList();
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Exam Question not found");
        }
    }

    @Override
    public List<ExamQuestion> findByExam(Exam exam) {
        TypedQuery<ExamQuestion> query = entityManager.createQuery(
                "select eq from ExamQuestion eq join fetch eq.question where eq.exam = :exam", ExamQuestion.class);
        query.setParameter("exam", exam);
        return query.getResultList();
    }
}
