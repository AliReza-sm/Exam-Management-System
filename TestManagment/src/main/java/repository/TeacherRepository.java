package repository;

import entity.Teacher;

import java.util.Optional;

public interface TeacherRepository extends CrudRepository<Teacher, Long> {
    Optional<Teacher> findByTeacherCode(String teacherCode);
}
