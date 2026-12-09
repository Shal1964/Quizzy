package id.ac.binus.quizzy.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.adapters.HistoryAdapter;
import id.ac.binus.quizzy.database.DatabaseHelper;
import id.ac.binus.quizzy.models.QuizHistory;
import id.ac.binus.quizzy.utils.SessionManager;

public class HistoryActivity extends AppCompatActivity {

    public static final String EXTRA_HISTORY_ID = "history_id";

    private RecyclerView rvHistory;
    private android.widget.TextView tvEmptyHistory;

    private HistoryAdapter historyAdapter;
    private DatabaseHelper databaseHelper;
    private SessionManager sessionManager;

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_history);

        // Mengatur system bar
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.main), (v, insets) -> {

                    Insets systemBars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    v.setPadding(
                            systemBars.left,
                            systemBars.top,
                            systemBars.right,
                            systemBars.bottom
                    );

                    return insets;
                }
        );

        // Inisialisasi database dan session
        databaseHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        // Menghubungkan komponen XML
        rvHistory = findViewById(R.id.rvHistory);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);

        // Mengatur RecyclerView
        rvHistory.setLayoutManager(new LinearLayoutManager(this));

        historyAdapter = new HistoryAdapter(
                new ArrayList<>(),
                this::openQuizResult
        );

        rvHistory.setAdapter(historyAdapter);

        // Mengatur Bottom Navigation
        setupBottomNavigation();
    }

    @Override
    protected void onResume() {
        super.onResume();

        // Memuat ulang riwayat setiap halaman dibuka
        loadHistory();
    }

    // Mengambil riwayat quiz dari SQLite
    private void loadHistory() {

        int userId = sessionManager.getUserId();

        // Jika tidak ada pengguna yang login
        if (!sessionManager.isLoggedIn() || userId == -1) {

            historyAdapter.updateData(new ArrayList<>());

            rvHistory.setVisibility(View.GONE);
            tvEmptyHistory.setVisibility(View.VISIBLE);

            return;
        }

        // Mengambil riwayat berdasarkan userId
        List<QuizHistory> historyList =
                databaseHelper.getHistoryByUser(userId);

        // Memasukkan data ke adapter
        historyAdapter.updateData(historyList);

        // Mengatur tampilan jika riwayat kosong
        if (historyList.isEmpty()) {

            rvHistory.setVisibility(View.GONE);
            tvEmptyHistory.setVisibility(View.VISIBLE);

        } else {

            rvHistory.setVisibility(View.VISIBLE);
            tvEmptyHistory.setVisibility(View.GONE);
        }
    }

    // Membuka detail hasil quiz yang dipilih
    private void openQuizResult(QuizHistory history) {

        Intent intent = new Intent(
                HistoryActivity.this,
                ResultActivity.class
        );

        intent.putExtra(
                EXTRA_HISTORY_ID,
                history.getId()
        );

        startActivity(intent);
    }

    // Mengatur Bottom Navigation
    private void setupBottomNavigation() {

        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Menghilangkan indikator ungu bawaan Material
        bottomNavigation.setItemBackgroundResource(
                android.R.color.transparent
        );

        // Warna ikon aktif dan tidak aktif
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] {}
        };

        int[] colors = new int[] {
                ContextCompat.getColor(this, R.color.pink),
                ContextCompat.getColor(this, android.R.color.black)
        };

        ColorStateList iconColors =
                new ColorStateList(states, colors);

        bottomNavigation.setItemIconTintList(iconColors);

        // Menandai History sebagai menu aktif
        bottomNavigation.setSelectedItemId(R.id.nav_history);

        // Mengatur perpindahan Activity
        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                Intent intent = new Intent(
                        HistoryActivity.this,
                        HomePage.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();

                return true;

            } else if (itemId == R.id.nav_history) {

                return true;

            } else if (itemId == R.id.nav_account) {

                Intent intent = new Intent(
                        HistoryActivity.this,
                        ProfileActivity.class
                );

                intent.addFlags(
                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                );

                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();

                return true;
            }

            return false;
        });
    }
}
