package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "questions")
@Setter
@Getter
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "question_format_type")
public abstract class Question extends BaseEntity<Long>{

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String text;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type_enum", nullable = false)
    private QuestionType questionType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_teacher_id", nullable = false)
    private Teacher createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_bank_id")
    private Course courseForBank;

    @OneToMany(mappedBy = "question")
     private List<ExamQuestion> examUsages = new ArrayList<>();

}
