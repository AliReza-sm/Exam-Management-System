package repository;

import entity.Exam;
import entity.ExamSession;
import entity.ExamSessionStatus;
import entity.Student;

import java.util.List;
import java.util.Optional;

public interface ExamSessionRepository extends CrudRepository<ExamSession, Long> {
    Optional<ExamSession> findByStudentAndExam(Student student, Exam exam);
    List<ExamSession> findByExam(Exam exam);
    List<ExamSession> findByStudent(Student student);
    List<ExamSession> findByStudentAndStatus(Student student, ExamSessionStatus status);
    List<ExamSession> findByExamAndStatus(Exam exam, ExamSessionStatus status);
}
