package id.ac.binus.quizzy.activities;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.fragments.HistoryFragment;
import id.ac.binus.quizzy.fragments.HomeFragment;
import id.ac.binus.quizzy.fragments.ProfileFragment;

public class HomePage extends AppCompatActivity {

    private static final int TAB_HOME = 0;
    private static final int TAB_HISTORY = 1;
    private static final int TAB_PROFILE = 2;

    private static final String KEY_TAB = "current_tab";
    private static final int COLOR_ACTIVE = 0xFFFF6FAE;   // pink
    private static final int COLOR_INACTIVE = 0xFF000000; // hitam

    private ImageView navHome, navHistory, navProfile;
    private int currentTab = TAB_HOME;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        navHome = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navProfile = findViewById(R.id.navProfile);

        navHome.setOnClickListener(v -> showTab(TAB_HOME));
        navHistory.setOnClickListener(v -> showTab(TAB_HISTORY));
        navProfile.setOnClickListener(v -> showTab(TAB_PROFILE));

        if (savedInstanceState == null) {
            showTab(TAB_HOME);
        } else {
            // Setelah rotasi layar: fragment dipulihkan otomatis, cukup warnai ulang ikon
            currentTab = savedInstanceState.getInt(KEY_TAB, TAB_HOME);
            updateNavColors();
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KEY_TAB, currentTab);
    }

    private void showTab(int tab) {
        boolean sudahAdaFragment =
                getSupportFragmentManager().findFragmentById(R.id.fragmentContainer) != null;
        if (tab == currentTab && sudahAdaFragment) {
            return; // tab yang sama, tidak perlu reload
        }

        Fragment fragment;
        switch (tab) {
            case TAB_HISTORY:
                fragment = new HistoryFragment();
                break;
            case TAB_PROFILE:
                fragment = new ProfileFragment();
                break;
            default:
                fragment = new HomeFragment();
                break;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();

        currentTab = tab;
        updateNavColors();
    }

    private void updateNavColors() {
        navHome.setColorFilter(currentTab == TAB_HOME ? COLOR_ACTIVE : COLOR_INACTIVE);
        navHistory.setColorFilter(currentTab == TAB_HISTORY ? COLOR_ACTIVE : COLOR_INACTIVE);
        navProfile.setColorFilter(currentTab == TAB_PROFILE ? COLOR_ACTIVE : COLOR_INACTIVE);
    }
}