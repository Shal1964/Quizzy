
package id.ac.binus.quizzy.models;

public class QuizHistory {

    private int id;
    private int userId;
    private String category;
    private String difficulty;
    private int score;
    private int total;
    private String playedAt;

    // Jumlah jawaban benar, dihitung dari total - wrong answers
    private int correctCount;

    public QuizHistory() {
    }

    public QuizHistory(
            int userId,
            String category,
            String difficulty,
            int score,
            int total,
            String playedAt
    ) {
        this.userId = userId;
        this.category = category;
        this.difficulty = difficulty;
        this.score = score;
        this.total = total;
        this.playedAt = playedAt;
    }

    public QuizHistory(
            int id,
            int userId,
            String category,
            String difficulty,
            int score,
            int total,
            String playedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.category = category;
        this.difficulty = difficulty;
        this.score = score;
        this.total = total;
        this.playedAt = playedAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public String getPlayedAt() {
        return playedAt;
    }

    public void setPlayedAt(String playedAt) {
        this.playedAt = playedAt;
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(int correctCount) {
        this.correctCount = correctCount;
    }
}
