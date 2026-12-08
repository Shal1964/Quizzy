package id.ac.binus.quizzy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import id.ac.binus.quizzy.R;

public class DifficultyFragment extends Fragment {

    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_KEY = "category_key";

    private String categoryName;
    private String categoryKey;
    private String selectedDifficulty = null;

    private TextView tvHard, tvMedium, tvEasy;

    public DifficultyFragment() {
        // Required empty public constructor
    }

    public static DifficultyFragment newInstance(String categoryName, String categoryKey) {
        DifficultyFragment fragment = new DifficultyFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_NAME, categoryName);
        args.putString(ARG_CATEGORY_KEY, categoryKey);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryName = getArguments().getString(ARG_CATEGORY_NAME);
            categoryKey = getArguments().getString(ARG_CATEGORY_KEY);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_difficulty, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvHard = view.findViewById(R.id.tvHard);
        tvMedium = view.findViewById(R.id.tvMedium);
        tvEasy = view.findViewById(R.id.tvEasy);
        TextView tvStart = view.findViewById(R.id.tvStart);

        tvHard.setOnClickListener(v -> selectDifficulty(tvHard, "hard"));
        tvMedium.setOnClickListener(v -> selectDifficulty(tvMedium, "medium"));
        tvEasy.setOnClickListener(v -> selectDifficulty(tvEasy, "easy"));

        tvStart.setOnClickListener(v -> {
            if (selectedDifficulty == null) {
                Toast.makeText(requireContext(), "Pilih tingkat kesulitan dulu",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer,
                            PackageFragment.newInstance(categoryName, categoryKey, selectedDifficulty))
                    .addToBackStack(null)
                    .commit();
        });
    }

    private void selectDifficulty(TextView selected, String difficulty) {
        tvHard.setSelected(selected == tvHard);
        tvMedium.setSelected(selected == tvMedium);
        tvEasy.setSelected(selected == tvEasy);
        selectedDifficulty = difficulty;
    }
}