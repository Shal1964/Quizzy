package id.ac.binus.quizzy.models;

public class WrongAnswer {
    private int id;
    private int historyId;
    private String question;
    private String userAnswer;
    private String correctAnswer;

    public WrongAnswer() {
    }

    public WrongAnswer(int historyId, String question, String userAnswer, String correctAnswer) {
        this.historyId = historyId;
        this.question = question;
        this.userAnswer = userAnswer;
        this.correctAnswer = correctAnswer;
    }

    public WrongAnswer(int id, int historyId, String question, String userAnswer, String correctAnswer) {
        this.id = id;
        this.historyId = historyId;
        this.question = question;
        this.userAnswer = userAnswer;
        this.correctAnswer = correctAnswer;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(String correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
}
