package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "options")
@Setter
@Getter
public class Option extends BaseEntity<Long> {

    @Column(nullable = false, columnDefinition = "TEXT")
    private String text;

    @Column(nullable = false)
    private boolean isCorrect;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "mcq_question_id", nullable = false)
    private MultipleChoiceQuestion question;
}
