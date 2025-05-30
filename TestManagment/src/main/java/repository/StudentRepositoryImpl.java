package repository;

import entity.Student;
import entity.User;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.Optional;

public class StudentRepositoryImpl extends CrudRepositoryImpl<Student, Long> implements StudentRepository {

    public StudentRepositoryImpl(EntityManager entityManager) {
        super(Student.class);
        this.entityManager = entityManager;
    }


    @Override
    public Optional<Student> findByStudentCode(String studentCode) {
        try {
            return Optional.ofNullable(entityManager.createQuery("select s from Student s where s.studentCode = :studentCode", Student.class)
                    .setParameter("studentCode", studentCode)
                    .getSingleResult());
        } catch (ResourceNotFoundException e) {
            throw new ResourceNotFoundException("Student with code " + studentCode + " not found");
        }
    }
}
