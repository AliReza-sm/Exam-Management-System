package repository;

import entity.Student;

import java.util.Optional;

public interface StudentRepository extends CrudRepository<Student, Long> {
    Optional<Student> findByStudentCode(String studentCode);
}
