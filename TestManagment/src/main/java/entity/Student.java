package entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "students")
@PrimaryKeyJoinColumn(name = "user_id")

public class Student extends User {

    @Column(name = "student_code", unique = true)
    private String studentCode;

//    @Column(nullable = false)
//    @NotBlank(message = "can not be blank")
//    private String major;

    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExamSession> examSessions = new ArrayList<>();

    @ManyToMany(mappedBy = "students")
    private List<Course> enrolledCourses = new ArrayList<>();

    public Student() {
    }



}
