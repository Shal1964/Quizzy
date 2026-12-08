package id.ac.binus.quizzy.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import id.ac.binus.quizzy.R;

public class HomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Id kartu di fragment_home.xml
        int[] cardIds = {
                R.id.cardArtLiterature, R.id.cardFilmTv,
                R.id.cardFoodDrink, R.id.cardGeneralKnowledge,
                R.id.cardGeography, R.id.cardHistory,
                R.id.cardMusic, R.id.cardScience,
                R.id.cardSocietyCulture, R.id.cardSports
        };

        // Nama kategori dari strings.xml
        int[] nameRes = {
                R.string.cat_art_literature, R.string.cat_film_tv,
                R.string.cat_food_drink, R.string.cat_general_knowledge,
                R.string.cat_geography, R.string.cat_history,
                R.string.cat_music, R.string.cat_science,
                R.string.cat_society_culture, R.string.cat_sports
        };

        // Kunci kategori untuk API (The Trivia API)
        String[] categoryKeys = {
                "arts_and_literature", "film_and_tv",
                "food_and_drink", "general_knowledge",
                "geography", "history",
                "music", "science",
                "society_and_culture", "sport_and_leisure"
        };

        for (int i = 0; i < cardIds.length; i++) {
            final int index = i;
            view.findViewById(cardIds[i]).setOnClickListener(v ->
                    openDifficulty(getString(nameRes[index]), categoryKeys[index]));
        }
    }

    private void openDifficulty(String categoryName, String categoryKey) {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragmentContainer,
                        DifficultyFragment.newInstance(categoryName, categoryKey))
                .addToBackStack(null)
                .commit();
    }
}