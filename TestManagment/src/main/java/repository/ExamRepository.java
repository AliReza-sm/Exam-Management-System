package repository;

import entity.Course;
import entity.Exam;
import entity.Student;

import java.time.LocalDateTime;
import java.util.List;

public interface ExamRepository extends CrudRepository<Exam, Long> {
    List<Exam> findByCourse(Course course);
    List<Exam> findByCourseAndEndTimeAfter(Course course, LocalDateTime time);
    List<Exam> findByCourseStudentsContainingAndEndTimeAfter(Student student, LocalDateTime time);
}
