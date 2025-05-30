package repository;

import entity.Course;
import entity.Exam;
import entity.Student;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.time.LocalDateTime;
import java.util.List;

public class ExamRepositoryImpl extends CrudRepositoryImpl<Exam, Long> implements ExamRepository {

    public ExamRepositoryImpl(EntityManager entityManager) {
        super(Exam.class);
        this.entityManager = entityManager;
    }


    @Override
    public List<Exam> findByCourse(Course course) {
        TypedQuery<Exam> query = entityManager.createQuery(
                "select e from Exam e where e.course = :course", Exam.class);
        query.setParameter("course", course);
        return query.getResultList();
    }

    @Override
    public List<Exam> findByCourseAndEndTimeAfter(Course course, LocalDateTime time) {
        TypedQuery<Exam> query = entityManager.createQuery(
                "select e from Exam e where e.course = :course and e.endTime > :time", Exam.class);
        query.setParameter("course", course);
        query.setParameter("time", time);
        return query.getResultList();
    }

    @Override
    public List<Exam> findByCourseStudentsContainingAndEndTimeAfter(Student student, LocalDateTime time) {
        TypedQuery<Exam> query = entityManager.createQuery(
                "select e from Exam e join e.course c join c.students s where s = :student and e.endTime > :time", Exam.class);
        query.setParameter("student", student);
        query.setParameter("time", time);
        return query.getResultList();
    }
}
