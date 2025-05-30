package entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@DiscriminatorValue("DESCRIPTIVE")
@Setter
@Getter
public class DescriptiveQuestion extends Question {
    public DescriptiveQuestion() {
        super();
        setQuestionType(QuestionType.DESCRIPTIVE);
    }
}
