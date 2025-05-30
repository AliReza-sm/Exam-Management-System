package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "answers")
@Setter
@Getter
public class Answer extends BaseEntity<Long>{
    @ManyToOne (optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_session_id", nullable = false)
    private ExamSession session;

    @ManyToOne (optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "exam_question_id", nullable = false)
    private ExamQuestion examQuestion;

    @Column
    private String responseText;

    @Column
    private Double awardedScore;
}
