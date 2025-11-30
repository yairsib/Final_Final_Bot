package org.example;

import java.util.ArrayList;
import java.util.List;

public class Survey {
    private List<SurveyQuestion> questions = new ArrayList<>();

    public void addQuestion(SurveyQuestion q) {
        if (questions.size() >= 3)
            throw new RuntimeException("ניתן להוסיף עד 3 שאלות בלבד");
        questions.add(q);
    }

    public List<SurveyQuestion> getQuestions() {
        return questions;
    }
}
