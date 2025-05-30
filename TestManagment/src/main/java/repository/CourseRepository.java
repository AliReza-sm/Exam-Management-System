package repository;

import entity.Course;
import entity.Teacher;
import entity.Term;
import entity.Student;

import java.util.List;

public interface CourseRepository extends CrudRepository<Course, Long> {

    List<Course> findByTeacher(Teacher teacher);
    List<Course> findByTerm(Term term);
    List<Course> findByStudentEnrolled(Student student);
}
