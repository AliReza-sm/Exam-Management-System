package repository;

import entity.Answer;
import entity.ExamQuestion;
import entity.ExamSession;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class AnswerRepositoryImpl extends CrudRepositoryImpl<Answer, Long> implements AnswerRepository {

    public AnswerRepositoryImpl(EntityManager entityManager) {
        super(Answer.class);
        this.entityManager = entityManager;
    }


    @Override
    public Optional<Answer> findBySessionAndExamQuestion(ExamSession session, ExamQuestion examQuestion) {
        try {
            TypedQuery<Answer> query = entityManager.createQuery(
                    "select a from Answer a where a.session = :session and a.examQuestion = :examQuestion", Answer.class);
            query.setParameter("session", session);
            query.setParameter("examQuestion", examQuestion);
            return Optional.ofNullable(query.getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("No answer found for session: " + session + " and examQuestion: " + examQuestion);
        }
    }

    @Override
    public List<Answer> findBySession(ExamSession session) {
        TypedQuery<Answer> query = entityManager.createQuery(
                "select a from Answer a join fetch a.examQuestion eq join fetch eq.question where a.session = :session", Answer.class);
        query.setParameter("session", session);
        return query.getResultList();
    }
}
