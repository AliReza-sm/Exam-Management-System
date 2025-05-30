package repository;

import entity.Course;
import entity.Question;
import entity.QuestionType;
import entity.Teacher;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class QuestionRepositoryImpl extends CrudRepositoryImpl<Question, Long> implements QuestionRepository {

    public QuestionRepositoryImpl(EntityManager entityManager) {
        super(Question.class);
        this.entityManager = entityManager;
    }

    @Override
    public List<Question> findByCreatedBy(Teacher teacher) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where q.createdBy = :teacher", Question.class);
        query.setParameter("teacher", teacher);
        return query.getResultList();
    }

    @Override
    public List<Question> findByCourseForBank(Course course) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where q.courseForBank = :course", Question.class);
        query.setParameter("course", course);
        return query.getResultList();
    }

    @Override
    public List<Question> findByTitleContaining(String title) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where lower(q.title) like lower(:title)", Question.class);
        query.setParameter("title", "%" + title + "%");
        return query.getResultList();
    }

    @Override
    public List<Question> findByTextContaining(String text) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where lower(q.text) like lower(:text)", Question.class);
        query.setParameter("text", "%" + text + "%");
        return query.getResultList();
    }

    @Override
    public List<Question> findByCreatedByAndCourseForBank(Teacher teacher, Course course) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where q.createdBy = :teacher and q.courseForBank = :course", Question.class);
        query.setParameter("teacher", teacher);
        query.setParameter("course", course);
        return query.getResultList();
    }

    @Override
    public List<Question> findByCreatedByAndQuestionType(Teacher teacher, QuestionType type) {
        TypedQuery<Question> query = entityManager.createQuery(
                "select q from Question q where q.createdBy = :teacher and q.questionType = :type", Question.class);
        query.setParameter("teacher", teacher);
        query.setParameter("type", type);
        return query.getResultList();
    }
}
