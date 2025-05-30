package repository;

import entity.Course;
import entity.Question;
import entity.QuestionType;
import entity.Teacher;

import java.util.List;

public interface QuestionRepository extends CrudRepository<Question, Long> {
    List<Question> findByCreatedBy(Teacher teacher);
    List<Question> findByCourseForBank(Course course);
    List<Question> findByTitleContaining(String title);
    List<Question> findByTextContaining(String text);
    List<Question> findByCreatedByAndCourseForBank(Teacher teacher, Course course);
    List<Question> findByCreatedByAndQuestionType(Teacher teacher, QuestionType type);
}
