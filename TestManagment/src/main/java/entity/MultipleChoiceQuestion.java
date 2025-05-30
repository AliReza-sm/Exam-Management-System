package entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("MULTIPLE_CHOICE")
@Setter
@Getter

public class MultipleChoiceQuestion extends Question {

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Option> options = new ArrayList<>();

    public MultipleChoiceQuestion() {
        super();
        setQuestionType(QuestionType.MULTIPLE_CHOICE);
    }

    public void addOption(Option option) {
        this.options.add(option);
        option.setQuestion(this);
    }

    public void removeOption(Option option) {
        this.options.remove(option);
        option.setQuestion(null);
    }

}
