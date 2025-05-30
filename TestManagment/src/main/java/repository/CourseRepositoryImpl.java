package repository;

import entity.Course;
import entity.Student;
import entity.Teacher;
import entity.Term;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class CourseRepositoryImpl extends CrudRepositoryImpl<Course, Long> implements CourseRepository {

    public CourseRepositoryImpl(EntityManager entityManager) {
        super(Course.class);
        this.entityManager = entityManager;
    }


    @Override
    public List<Course> findByTeacher(Teacher teacher) {
        TypedQuery<Course> query = entityManager.createQuery(
                "select c from Course c where c.teacher = :teacher", Course.class);
        query.setParameter("teacher", teacher);
        return query.getResultList();
    }


    @Override
    public List<Course> findByTerm(Term term) {
        TypedQuery<Course> query = entityManager.createQuery(
                "select c from Course c where c.term = :term", Course.class);
        query.setParameter("term", term);
        return query.getResultList();
    }

    @Override
    public List<Course> findByStudentEnrolled(Student student) {
        TypedQuery<Course> query = entityManager.createQuery(
                "select c from Course c join c.students s where s = :student", Course.class);
        query.setParameter("student", student);
        return query.getResultList();
    }
}
