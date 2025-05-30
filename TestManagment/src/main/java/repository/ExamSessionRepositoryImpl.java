package repository;

import entity.Exam;
import entity.ExamSession;
import entity.ExamSessionStatus;
import entity.Student;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

public class ExamSessionRepositoryImpl extends CrudRepositoryImpl<ExamSession, Long> implements ExamSessionRepository {

    public ExamSessionRepositoryImpl(EntityManager entityManager) {
        super(ExamSession.class);
        this.entityManager = entityManager;
    }


    @Override
    public Optional<ExamSession> findByStudentAndExam(Student student, Exam exam) {
        try {
            TypedQuery<ExamSession> query = entityManager.createQuery(
                    "select es from ExamSession es where es.student = :student and es.exam = :exam", ExamSession.class);
            query.setParameter("student", student);
            query.setParameter("exam", exam);
            return Optional.ofNullable(query.getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Exam session not found");
        }
    }

    @Override
    public List<ExamSession> findByExam(Exam exam) {
        TypedQuery<ExamSession> query = entityManager.createQuery(
                "select es from ExamSession es where es.exam = :exam", ExamSession.class);
        query.setParameter("exam", exam);
        return query.getResultList();
    }

    @Override
    public List<ExamSession> findByStudent(Student student) {
        TypedQuery<ExamSession> query = entityManager.createQuery(
                "select es from ExamSession es where es.student = :student", ExamSession.class);
        query.setParameter("student", student);
        return query.getResultList();
    }

    @Override
    public List<ExamSession> findByStudentAndStatus(Student student, ExamSessionStatus status) {
        TypedQuery<ExamSession> query = entityManager.createQuery(
                "select es from ExamSession es where es.student = :student and es.status = :status", ExamSession.class);
        query.setParameter("student", student);
        query.setParameter("status", status);
        return query.getResultList();
    }

    @Override
    public List<ExamSession> findByExamAndStatus(Exam exam, ExamSessionStatus status) {
        TypedQuery<ExamSession> query = entityManager.createQuery(
                "select es from ExamSession es where es.exam = :exam and es.status = :status", ExamSession.class);
        query.setParameter("exam", exam);
        query.setParameter("status", status);
        return query.getResultList();
    }
}
