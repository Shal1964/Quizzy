package id.ac.binus.quizzy.models;

public class QuizPackage {

    private final String title;
    private final int questionCount;
    private final String questionsJson;

    public QuizPackage(String title, int questionCount, String questionsJson) {
        this.title = title;
        this.questionCount = questionCount;
        this.questionsJson = questionsJson;
    }

    public String getTitle() {
        return title;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public String getQuestionsJson() {
        return questionsJson;
    }
}