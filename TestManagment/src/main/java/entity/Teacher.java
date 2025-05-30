package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
@Table(name = "teachers")
@PrimaryKeyJoinColumn(name = "user_id")

public class Teacher extends User {

    @Column(name = "teacher_code", unique = true)
    private String teacherCode;

    @OneToMany(mappedBy = "teacher")
    private List<Course> coursesTaught = new ArrayList<>();

    @OneToMany(mappedBy = "createdBy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questionsAuthored = new ArrayList<>();

    public Teacher() {

    }

}
