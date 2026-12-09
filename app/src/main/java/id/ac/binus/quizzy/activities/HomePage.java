
package id.ac.binus.quizzy.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.fragments.HomeFragment;

public class HomePage extends AppCompatActivity {

    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);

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

        // Menghubungkan Bottom Navigation
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Menghilangkan indikator ungu bawaan Material
        bottomNavigation.setItemBackgroundResource(
                android.R.color.transparent
        );

        // Mengatur warna ikon aktif dan tidak aktif
        int[][] states = new int[][] {
                new int[] { android.R.attr.state_checked },
                new int[] {}
        };

        int[] colors = new int[] {
                ContextCompat.getColor(this, R.color.pink),
                ContextCompat.getColor(this, android.R.color.black)
        };

        ColorStateList iconColors = new ColorStateList(states, colors);

        bottomNavigation.setItemIconTintList(iconColors);

        // Menampilkan HomeFragment pertama kali
        if (savedInstanceState == null) {
            showHomeFragment();
        }

        // Menandai Home sebagai menu aktif
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        // Mengatur navigasi setiap menu
        bottomNavigation.setOnItemSelectedListener(item -> {

            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {

                showHomeFragment();
                return true;

            } else if (itemId == R.id.nav_history) {

                Intent intent = new Intent(
                        HomePage.this,
                        HistoryActivity.class
                );

                startActivity(intent);
                overridePendingTransition(0, 0);

                return false;

            } else if (itemId == R.id.nav_account) {

                Intent intent = new Intent(
                        HomePage.this,
                        ProfileActivity.class
                );

                startActivity(intent);
                overridePendingTransition(0, 0);

                return false;
            }

            return false;
        });
    }

    // Menampilkan halaman Home
    private void showHomeFragment() {

        if (getSupportFragmentManager().findFragmentById(
                R.id.fragmentContainer
        ) instanceof HomeFragment) {
            return;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragmentContainer,
                        new HomeFragment()
                )
                .commit();
    }
}
