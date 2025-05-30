package entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "courses")
@Setter
@Getter

public class Course extends BaseEntity<Long> {


    @Column(nullable = false)
    private String courseName;

    @Temporal(TemporalType.DATE)
    @Column(nullable = false)
    private LocalDate examDate;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private Teacher teacher;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "term_id", nullable = false)
    private Term term;

    @ManyToMany
    @JoinTable(name = "course_student_enrollments",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "student_id"))
    private List<Student> students = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Exam> exams = new ArrayList<>();

    @OneToMany(mappedBy = "courseForBank", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH})
    private List<Question> questionBank = new ArrayList<>();

    public void addStudent(Student student) {
        this.students.add(student);
        student.getEnrolledCourses().add(this);
    }

    public void removeStudent(Student student) {
        this.students.remove(student);
        student.getEnrolledCourses().remove(this);
    }

    public void addQuestionToBank(Question question) {
        this.questionBank.add(question);
        question.setCourseForBank(this);
    }

    public void removeQuestionFromBank(Question question) {
        this.questionBank.remove(question);
        question.setCourseForBank(null);
    }

    public void addExam(Exam exam) {
        this.exams.add(exam);
        exam.setCourse(this);
    }

    public void removeExam(Exam exam) {
        if (this.exams != null) {
            this.exams.remove(exam);
            exam.setCourse(null);
        }
    }

}
