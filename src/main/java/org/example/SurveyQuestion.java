package org.example;

import java.util.ArrayList;
import java.util.List;

public class SurveyQuestion {
    private String question;
    private List<String> answers;

    public SurveyQuestion(String question, List<String> answers) {
        this.question = question;
        this.answers = new ArrayList<>(answers);
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getAnswers() {
        return answers;
    }

    public static SurveyQuestion fromGPT(String text) {
        String q = "";
        List<String> ans = new ArrayList<>();

        String[] lines = text.split("\n");

        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("שאלה:")) {
                q = line.substring("שאלה:".length()).trim();
            } else if (line.startsWith("תשובה:")) {
                ans.add(line.substring("תשובה:".length()).trim());
            }
        }

        if (q.isEmpty() || ans.size() < 2)
            throw new RuntimeException("פורמט GPT לא תקין:\n" + text);

        return new SurveyQuestion(q, ans);
    }
}
