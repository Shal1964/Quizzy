
package id.ac.binus.quizzy.models;

import java.util.List;

public class TriviaQuestion {

    private String id;
    private String category;
    private String difficulty;

    private QuestionContent question;

    private String correctAnswer;
    private List<String> incorrectAnswers;

    private List<String> tags;
    private String type;
    private List<String> regions;
    private boolean isNiche;

    private String hint;
    private String explanation;

    // Getters
    public String getId() {
        return id;
    }

    public String getCategory() {
        return category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public QuestionContent getQuestion() {
        return question;
    }

    public String getQuestionText() {
        return question != null ? question.getText() : "";
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public List<String> getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public List<String> getTags() {
        return tags;
    }

    public String getType() {
        return type;
    }

    public List<String> getRegions() {
        return regions;
    }

    public boolean isNiche() {
        return isNiche;
    }

    public String getHint() {
        return hint;
    }

    public String getExplanation() {
        return explanation;
    }

    // Model untuk object question dari API
    public static class QuestionContent {

        private String text;

        public String getText() {
            return text;
        }
    }
}
