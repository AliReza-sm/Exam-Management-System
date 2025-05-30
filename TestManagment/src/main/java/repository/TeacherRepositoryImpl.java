package repository;

import entity.Teacher;
import exception.ResourceNotFoundException;
import jakarta.persistence.EntityManager;

import java.util.Optional;

public class TeacherRepositoryImpl extends CrudRepositoryImpl<Teacher, Long> implements TeacherRepository {

    public TeacherRepositoryImpl(EntityManager entityManager) {
        super(Teacher.class);
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Teacher> findByTeacherCode(String teacherCode) {
        try {
            return Optional.ofNullable(entityManager.createQuery
                            ("select t from Teacher t where t.teacherCode = :teacherCode", Teacher.class)
                    .setParameter("teacherCode", teacherCode)
                    .getSingleResult());
        } catch (ResourceNotFoundException e){
            throw new ResourceNotFoundException("Teacher with teacherCode " + teacherCode + " not found");
        }
    }
}
