package id.ac.binus.quizzy.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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
import id.ac.binus.quizzy.models.QuizHistory;
import id.ac.binus.quizzy.models.WrongAnswer;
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

    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private boolean isHistoryMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        // Mengatur system bar tanpa menghilangkan padding XML
        View main = findViewById(R.id.main);

        int left = main.getPaddingLeft();
        int top = main.getPaddingTop();
        int right = main.getPaddingRight();
        int bottom = main.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(main, (v, insets) -> {

            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars()
            );

            v.setPadding(
                    left + systemBars.left,
                    top + systemBars.top,
                    right + systemBars.right,
                    bottom + systemBars.bottom
            );

            return insets;
        });

        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Memeriksa apakah halaman dibuka dari History
        isHistoryMode = getIntent().hasExtra(
                HistoryActivity.EXTRA_HISTORY_ID
        );

        if (isHistoryMode) {

            // Mengambil data kuis lama dari SQLite
            if (!loadHistoryData()) {

                Toast.makeText(
                        this,
                        "Riwayat kuis tidak ditemukan.",
                        Toast.LENGTH_SHORT
                ).show();

                finish();
                return;
            }

        } else {

            // Mengambil data hasil kuis yang baru selesai
            readIntentData();

            // Memisahkan jawaban benar dan salah
            splitAnswers();
        }

        showSummary();
        setupLists();
        setupButtons();

        // Hanya kuis baru yang disimpan ke database.
        // Riwayat lama tidak boleh disimpan ulang.
        if (!isHistoryMode && savedInstanceState == null) {
            saveToDatabase();
        }
    }

    // =========================================
    // MEMBACA DATA KUIS BARU DARI INTENT
    // =========================================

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

        if (categoryName == null) {
            categoryName = "Random Mix";
        }

        if (difficulty == null) {
            difficulty = "any";
        }

        if (questions == null) {
            questions = new ArrayList<>();
        }

        if (userAnswers == null) {
            userAnswers = new ArrayList<>();
        }

        if (correctAnswers == null) {
            correctAnswers = new ArrayList<>();
        }

        if (isCorrect == null) {
            isCorrect = new boolean[questions.size()];
        }
    }

    // =========================================
    // MEMBACA DATA KUIS LAMA DARI SQLITE
    // =========================================

    private boolean loadHistoryData() {

        // Mengambil ID riwayat dari Intent.
        // Menggunakan Number agar bisa membaca extra bertipe Integer
        // maupun Long.
        Bundle extras = getIntent().getExtras();

        if (extras == null) {
            return false;
        }

        Object idValue = extras.get(
                HistoryActivity.EXTRA_HISTORY_ID
        );

        if (!(idValue instanceof Number)) {
            return false;
        }

        long historyIdValue = ((Number) idValue).longValue();

        if (historyIdValue <= 0 || historyIdValue > Integer.MAX_VALUE) {
            return false;
        }

        int historyId = (int) historyIdValue;

        // Memastikan pengguna masih login
        if (!sessionManager.isLoggedIn()) {
            return false;
        }

        int userId = sessionManager.getUserId();

        if (userId == -1) {
            return false;
        }

        // Mengambil riwayat berdasarkan ID dan pemiliknya
        QuizHistory history = databaseHelper.getHistoryById(
                historyId,
                userId
        );

        if (history == null) {
            return false;
        }

        // Mengisi informasi hasil kuis
        categoryName = history.getCategory();
        difficulty = history.getDifficulty();

        points = history.getScore();
        correctCount = history.getCorrectCount();
        total = history.getTotal();

        // Mengambil jawaban yang salah dari tabel wrong_answers
        List<WrongAnswer> savedWrongAnswers =
                databaseHelper.getWrongAnswersByHistory(historyId);

        int number = 1;

        for (WrongAnswer wrongAnswer : savedWrongAnswers) {

            AnswerItem item = new AnswerItem(
                    number++,
                    wrongAnswer.getQuestion(),
                    wrongAnswer.getUserAnswer(),
                    wrongAnswer.getCorrectAnswer()
            );

            wrongItems.add(item);
        }

        // Pada database saat ini hanya jawaban salah
        // yang disimpan untuk setiap riwayat.
        return true;
    }

    // =========================================
    // MEMISAHKAN JAWABAN KUIS BARU
    // =========================================

    private void splitAnswers() {

        // Memastikan semua array memiliki data yang sesuai
        int answerCount = Math.min(
                questions.size(),
                Math.min(
                        userAnswers.size(),
                        Math.min(
                                correctAnswers.size(),
                                isCorrect.length
                        )
                )
        );

        for (int i = 0; i < answerCount; i++) {

            AnswerItem item = new AnswerItem(
                    i + 1,
                    questions.get(i),
                    userAnswers.get(i),
                    correctAnswers.get(i)
            );

            if (isCorrect[i]) {
                correctItems.add(item);
            } else {
                wrongItems.add(item);
            }
        }
    }

    // =========================================
    // MENAMPILKAN RINGKASAN HASIL KUIS
    // =========================================

    private void showSummary() {

        TextView tvTitle = findViewById(R.id.tv_message_title);
        TextView tvSubtitle = findViewById(R.id.tv_message_subtitle);
        TextView tvScore = findViewById(R.id.tv_score);

        double ratio = total == 0
                ? 0
                : (double) correctCount / total;

        if (ratio == 1.0) {

            tvTitle.setText("Perfect!");
            tvSubtitle.setText("You got every question right!");

        } else if (ratio >= 0.8) {

            tvTitle.setText("Congrats!");
            tvSubtitle.setText("You really know your stuff.");

        } else if (ratio >= 0.6) {

            tvTitle.setText("Good Job!");
            tvSubtitle.setText("Nice work, keep it up.");

        } else if (ratio >= 0.4) {

            tvTitle.setText("Nice Try!");
            tvSubtitle.setText("You're getting there.");

        } else {

            tvTitle.setText("Don't Give Up!");
            tvSubtitle.setText("Every quiz makes you smarter.");
        }

        tvScore.setText(
                correctCount + " / " + total
                        + " correct · " + points + " points"
        );
    }

    // =========================================
    // MENAMPILKAN DAFTAR JAWABAN
    // =========================================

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

        rvAnswers.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvAnswers.setAdapter(
                new ResultAnswerAdapter(rows)
        );
    }

    // =========================================
    // MENGATUR TOMBOL
    // =========================================

    private void setupButtons() {

        MaterialButton btnPlayAgain = findViewById(R.id.btn_play_again);
        MaterialButton btnHome = findViewById(R.id.btn_home);

        btnPlayAgain.setOnClickListener(v -> finish());

        btnHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultActivity.this,
                    HomePage.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);
            finish();
        });
    }

    // =========================================
    // MENYIMPAN HASIL KUIS BARU
    // =========================================

    private void saveToDatabase() {

        // Pastikan pengguna sudah login
        if (!sessionManager.isLoggedIn()) {
            return;
        }

        int userId = sessionManager.getUserId();

        if (userId == -1) {
            return;
        }

        long historyId = databaseHelper.insertQuizHistory(
                userId,
                categoryName,
                difficulty,
                points,
                total
        );

        if (historyId == -1) {
            return;
        }

        // Menyimpan jawaban yang salah
        for (AnswerItem item : wrongItems) {

            databaseHelper.insertWrongAnswer(
                    historyId,
                    item.question,
                    item.userAnswer,
                    item.correctAnswer
            );
        }
    }
}