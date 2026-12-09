package id.ac.binus.quizzy.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.os.CountDownTimer;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.api.TriviaRepository;
import id.ac.binus.quizzy.models.TriviaQuestion;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class QuizActivity extends AppCompatActivity {
    private static final int TOTAL_QUESTIONS = 10;
    private static final long TIME_PER_QUESTION = 30_000;
    private static final int BASE_POINTS = 100;
    private static final int POINTS_PER_SECOND = 10;


    private TextView tvCategory, tvQuestionCount, tvTimer, tvPoints;
    private TextView tvCorrectCount, tvWrongCount, tvQuestion;
    private LinearProgressIndicator progressQuiz;
    private MaterialButton btnSubmit;
    private MaterialButton[] optionButtons;


    private String category;
    private String categoryName;
    private String difficulty;

    private final TriviaRepository repository = new TriviaRepository();
    private List<TriviaQuestion> questions = new ArrayList<>();
    private int currentIndex = 0;
    private int points = 0;
    private int correctCount = 0;
    private int wrongCount = 0;
    private String selectedAnswer = null;
    private MaterialButton selectedButton = null;
    private boolean answered = false;
    private CountDownTimer timer;
    private long millisLeft = TIME_PER_QUESTION;


    private final ArrayList<String> summaryQuestions = new ArrayList<>();
    private final ArrayList<String> summaryUserAnswers = new ArrayList<>();
    private final ArrayList<String> summaryCorrectAnswers = new ArrayList<>();
    private boolean[] summaryIsCorrect = new boolean[TOTAL_QUESTIONS];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_quiz);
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

        bindViews();
        readIntentData();
        setupClickListeners();
        loadQuestions();
    }


    private void bindViews() {
        tvCategory = findViewById(R.id.tv_category);
        tvQuestionCount = findViewById(R.id.tv_question_count);
        tvTimer = findViewById(R.id.tv_timer);
        tvPoints = findViewById(R.id.tv_points);
        tvCorrectCount = findViewById(R.id.tv_correct_count);
        tvWrongCount = findViewById(R.id.tv_wrong_count);
        tvQuestion = findViewById(R.id.tv_question);
        progressQuiz = findViewById(R.id.progress_quiz);
        btnSubmit = findViewById(R.id.btn_submit);

        optionButtons = new MaterialButton[]{
                findViewById(R.id.opt_a),
                findViewById(R.id.opt_b),
                findViewById(R.id.opt_c),
                findViewById(R.id.opt_d)
        };
    }

    private void readIntentData() {
        category = getIntent().getStringExtra("category");
        categoryName = getIntent().getStringExtra("category_name");
        difficulty = getIntent().getStringExtra("difficulty");

        if (categoryName == null) categoryName = "Random Mix";
        tvCategory.setText(categoryName);
    }

    private void setupClickListeners() {
        ImageView ivBack = findViewById(R.id.iv_back);
        ivBack.setOnClickListener(v -> confirmQuit());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                confirmQuit();
            }
        });

        for (MaterialButton button : optionButtons) {
            button.setOnClickListener(v -> selectAnswer((MaterialButton) v));
        }


        btnSubmit.setOnClickListener(v -> {
            if (!answered) {
                checkAnswer(false);
            } else {
                goToNextQuestion();
            }
        });
        btnSubmit.setEnabled(false);
    }

    private void loadQuestions() {
        // Soal dari paket sudah ada, tidak perlu ambil dari API lagi
        String json = getIntent().getStringExtra("questions_json");
        if (json != null) {
            startQuiz(Arrays.asList(new Gson().fromJson(json, TriviaQuestion[].class)));
            return;
        }

        tvQuestion.setText("Loading questions...");

        repository.getQuestions(TOTAL_QUESTIONS, category, difficulty,
                new Callback<List<TriviaQuestion>>() {
                    @Override
                    public void onResponse(Call<List<TriviaQuestion>> call,
                                           Response<List<TriviaQuestion>> response) {
                        if (response.isSuccessful() && response.body() != null
                                && !response.body().isEmpty()) {
                            startQuiz(response.body());
                        } else {
                            showErrorAndClose("No questions found, try another category or difficulty");
                        }
                    }

                    @Override
                    public void onFailure(Call<List<TriviaQuestion>> call, Throwable t) {
                        showErrorAndClose("No internet connection");
                    }
                });
    }

    private void startQuiz(List<TriviaQuestion> loadedQuestions) {
        questions = loadedQuestions;
        summaryIsCorrect = new boolean[questions.size()];
        progressQuiz.setMax(questions.size());
        showQuestion();
    }

    private void showQuestion() {
        TriviaQuestion question = questions.get(currentIndex);

        answered = false;
        selectedAnswer = null;
        selectedButton = null;
        for (int i = 0; i < optionButtons.length; i++) {
            optionButtons[i].setIcon(null);
            resetOptionStyle(i);
        }

        int number = currentIndex + 1;
        tvQuestionCount.setText("Question " + number + " out of " + questions.size());
        progressQuiz.setProgress(number);
        tvQuestion.setText(getQuestionText(question));

        List<String> answers = new ArrayList<>(getIncorrectAnswers(question));
        answers.add(getCorrectAnswer(question));
        Collections.shuffle(answers);

        for (int i = 0; i < optionButtons.length; i++) {
            if (i < answers.size()) {
                optionButtons[i].setText(answers.get(i));
                optionButtons[i].setVisibility(android.view.View.VISIBLE);
            } else {
                optionButtons[i].setVisibility(android.view.View.GONE);
            }
        }

        btnSubmit.setText("Submit");
        btnSubmit.setEnabled(false);

        startTimer();
    }

    private void selectAnswer(MaterialButton button) {
        if (answered) return; // can't change after submit

        selectedButton = button;
        selectedAnswer = button.getText().toString();

        for (int i = 0; i < optionButtons.length; i++) {
            resetOptionStyle(i);
            if (optionButtons[i] == button) {
                applySelectedStyle(i);
            } else {
                optionButtons[i].setAlpha(0.45f);
                optionButtons[i].setElevation(0);
            }
        }

        btnSubmit.setEnabled(true);
    }

    private void resetOptionStyle(int index) {
        MaterialButton button = optionButtons[index];
        button.setStrokeWidth(dpToPx(1));
        button.setScaleX(1f);
        button.setScaleY(1f);
        button.setAlpha(1f);
        button.setElevation(dpToPx(6));
    }

    private void applySelectedStyle(int index) {
        MaterialButton button = optionButtons[index];
        button.setStrokeWidth(dpToPx(2));
        button.setScaleX(1.03f);
        button.setScaleY(1.03f);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();
        millisLeft = TIME_PER_QUESTION;
        tvTimer.setText(formatTime(millisLeft));

        timer = new CountDownTimer(TIME_PER_QUESTION, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                millisLeft = millisUntilFinished;
                tvTimer.setText(formatTime(millisUntilFinished));
            }

            @Override
            public void onFinish() {
                millisLeft = 0;
                tvTimer.setText("00:00");
                checkAnswer(true);
            }
        }.start();
    }

    private String formatTime(long millis) {
        int seconds = (int) Math.ceil(millis / 1000.0);
        return String.format(Locale.getDefault(), "00:%02d", seconds);
    }


    private void checkAnswer(boolean timeUp) {
        if (answered) return;
        answered = true;
        if (timer != null) timer.cancel();

        TriviaQuestion question = questions.get(currentIndex);
        String correctAnswer = getCorrectAnswer(question);
        boolean isCorrect = !timeUp
                && selectedAnswer != null
                && selectedAnswer.equals(correctAnswer);

        if (isCorrect) {
            int secondsLeft = (int) Math.ceil(millisLeft / 1000.0);
            points += BASE_POINTS + (secondsLeft * POINTS_PER_SECOND);
            correctCount++;
        } else {
            wrongCount++;
        }


        for (MaterialButton button : optionButtons) {
            button.setAlpha(1f);
            button.setElevation(dpToPx(6));
            String text = button.getText().toString();
            if (text.equals(correctAnswer)) {
                setResultIcon(button, R.drawable.ic_check, R.color.dark_green);
            } else if (button == selectedButton) {
                setResultIcon(button, R.drawable.ic_close, R.color.dark_pink);
            }
        }


        tvPoints.setText(String.valueOf(points));
        tvCorrectCount.setText(String.valueOf(correctCount));
        tvWrongCount.setText(String.valueOf(wrongCount));


        summaryQuestions.add(getQuestionText(question));
        summaryUserAnswers.add(selectedAnswer == null ? "(no answer)" : selectedAnswer);
        summaryCorrectAnswers.add(correctAnswer);
        summaryIsCorrect[currentIndex] = isCorrect;

        if (timeUp) {
            Toast.makeText(this, "Time's up!", Toast.LENGTH_SHORT).show();
        }

        boolean isLast = currentIndex == questions.size() - 1;
        btnSubmit.setText(isLast ? "See Result" : "Next");
        btnSubmit.setEnabled(true);
    }

    private void setResultIcon(MaterialButton button, int iconRes, int colorRes) {
        button.setIcon(ContextCompat.getDrawable(this, iconRes));
        button.setIconTint(ColorStateList.valueOf(ContextCompat.getColor(this, colorRes)));
    }


    private void goToNextQuestion() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion();
        } else {
            goToResult();
        }
    }

    private void goToResult() {
        Intent intent = new Intent(QuizActivity.this, ResultActivity.class);
        intent.putExtra("category", category);
        intent.putExtra("category_name", categoryName);
        intent.putExtra("difficulty", difficulty);
        intent.putExtra("points", points);
        intent.putExtra("correct_count", correctCount);
        intent.putExtra("wrong_count", wrongCount);
        intent.putExtra("total", questions.size());
        intent.putStringArrayListExtra("questions", summaryQuestions);
        intent.putStringArrayListExtra("user_answers", summaryUserAnswers);
        intent.putStringArrayListExtra("correct_answers", summaryCorrectAnswers);
        intent.putExtra("is_correct", summaryIsCorrect);
        startActivity(intent);
        finish();
    }


    private String getQuestionText(TriviaQuestion q) {
        return q.getQuestionText();
    }

    private String getCorrectAnswer(TriviaQuestion q) {
        return q.getCorrectAnswer() != null ? q.getCorrectAnswer() : "";
    }

    private List<String> getIncorrectAnswers(TriviaQuestion q) {
        return q.getIncorrectAnswers() != null ? q.getIncorrectAnswers() : new ArrayList<>();
    }


    private void confirmQuit() {
        new AlertDialog.Builder(this)
                .setTitle("Quit quiz?")
                .setMessage("Your progress will be lost.")
                .setPositiveButton("Quit", (dialog, which) -> finish())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showErrorAndClose(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        finish();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}