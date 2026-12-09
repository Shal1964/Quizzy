package id.ac.binus.quizzy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.adapters.ResultAnswerAdapter;
import id.ac.binus.quizzy.adapters.ResultAnswerAdapter.AnswerItem;
import id.ac.binus.quizzy.adapters.ResultAnswerAdapter.Row;
import id.ac.binus.quizzy.database.DatabaseHelper;
import id.ac.binus.quizzy.utils.SessionManager;

public class ResultActivity extends AppCompatActivity {

    private String categoryName;
    private String difficulty;
    private int points;
    private int correctCount;
    private int total;
    private ArrayList<String> questions;
    private ArrayList<String> userAnswers;
    private ArrayList<String> correctAnswers;
    private boolean[] isCorrect;

    private final List<AnswerItem> correctItems = new ArrayList<>();
    private final List<AnswerItem> wrongItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);
        View main = findViewById(R.id.main);
        // Simpan padding dari XML supaya tidak tertimpa saat ditambah system bar
        int left = main.getPaddingLeft(), top = main.getPaddingTop();
        int right = main.getPaddingRight(), bottom = main.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(left + systemBars.left, top + systemBars.top,
                    right + systemBars.right, bottom + systemBars.bottom);
            return insets;
        });

        readIntentData();
        splitAnswers();
        showSummary();
        setupLists();
        setupButtons();

        if (savedInstanceState == null) {
            saveToDatabase();
        }
    }

    private void readIntentData() {
        Intent intent = getIntent();
        categoryName = intent.getStringExtra("category_name");
        difficulty = intent.getStringExtra("difficulty");
        points = intent.getIntExtra("points", 0);
        correctCount = intent.getIntExtra("correct_count", 0);
        total = intent.getIntExtra("total", 0);
        questions = intent.getStringArrayListExtra("questions");
        userAnswers = intent.getStringArrayListExtra("user_answers");
        correctAnswers = intent.getStringArrayListExtra("correct_answers");
        isCorrect = intent.getBooleanArrayExtra("is_correct");

        if (categoryName == null) categoryName = "Random Mix";
        if (difficulty == null) difficulty = "any";
        if (questions == null) questions = new ArrayList<>();
        if (userAnswers == null) userAnswers = new ArrayList<>();
        if (correctAnswers == null) correctAnswers = new ArrayList<>();
        if (isCorrect == null) isCorrect = new boolean[questions.size()];
    }

    private void splitAnswers() {
        for (int i = 0; i < questions.size(); i++) {
            AnswerItem item = new AnswerItem(i + 1, questions.get(i),
                    userAnswers.get(i), correctAnswers.get(i));
            if (isCorrect[i]) {
                correctItems.add(item);
            } else {
                wrongItems.add(item);
            }
        }
    }

    private void showSummary() {
        TextView tvTitle = findViewById(R.id.tv_message_title);
        TextView tvSubtitle = findViewById(R.id.tv_message_subtitle);
        TextView tvScore = findViewById(R.id.tv_score);

        double ratio = total == 0 ? 0 : (double) correctCount / total;

        if (ratio == 1.0) {
            tvTitle.setText("Perfect!");
            tvSubtitle.setText("You got every question right!");
        } else if (ratio >= 0.8) {
            tvTitle.setText("Congrats!");
            tvSubtitle.setText("You really know your stuff.");
        } else if (ratio >= 0.6) {
            tvTitle.setText("Good Job!");
            tvSubtitle.setText("Nice work, keep it up!");
        } else if (ratio >= 0.4) {
            tvTitle.setText("Nice Try!");
            tvSubtitle.setText("You're getting there.");
        } else {
            tvTitle.setText("Don't Give Up!");
            tvSubtitle.setText("Every quiz makes you smarter.");
        }

        tvScore.setText(correctCount + " / " + total + " correct · " + points + " points");
    }

    private void setupLists() {
        List<Row> rows = new ArrayList<>();

        if (!correctItems.isEmpty()) {
            rows.add(Row.header("Correct Answer", true));
            for (AnswerItem item : correctItems) {
                rows.add(Row.answer(item, true));
            }
        }
        if (!wrongItems.isEmpty()) {
            rows.add(Row.header("Wrong Answer", false));
            for (AnswerItem item : wrongItems) {
                rows.add(Row.answer(item, false));
            }
        }

        RecyclerView rvAnswers = findViewById(R.id.rv_answers);
        rvAnswers.setLayoutManager(new LinearLayoutManager(this));
        rvAnswers.setAdapter(new ResultAnswerAdapter(rows));
    }

    private void setupButtons() {
        MaterialButton btnPlayAgain = findViewById(R.id.btn_play_again);
        MaterialButton btnHome = findViewById(R.id.btn_home);

        btnPlayAgain.setOnClickListener(v -> finish());

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(ResultActivity.this, HomePage.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void saveToDatabase() {
        SessionManager session = new SessionManager(this);
        DatabaseHelper db = new DatabaseHelper(this);

        long historyId = db.insertQuizHistory(
                session.getUserId(), categoryName, difficulty, points, total);

        if (historyId == -1) return;

        for (AnswerItem item : wrongItems) {
            db.insertWrongAnswer(historyId, item.question, item.userAnswer, item.correctAnswer);
        }
    }
}