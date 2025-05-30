package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "exam_sessions")
@Setter
@Getter
public class ExamSession extends BaseEntity<Long>{

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @Column
    private LocalDateTime attemptStartTime;

    @Column
    private LocalDateTime submissionTime;

    @Column
    private Double calculatedScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ExamSessionStatus status = ExamSessionStatus.NOT_STARTED;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Answer> answers = new ArrayList<>();

    public void addAnswer(Answer answer) {
        this.answers.add(answer);
        answer.setSession(this);
    }

}
