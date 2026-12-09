package id.ac.binus.quizzy.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.activities.QuizActivity;
import id.ac.binus.quizzy.adapters.PackageAdapter;
import id.ac.binus.quizzy.models.QuizPackage;

public class PackageFragment extends Fragment {

    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_KEY = "category_key";
    private static final String ARG_DIFFICULTY = "difficulty";
    private static final int QUESTIONS_PER_QUIZ = 10;

    private String categoryName;
    private String categoryKey;
    private String difficulty;

    private PackageAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvMessage;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PackageFragment() {
        // Required empty public constructor
    }

    public static PackageFragment newInstance(String categoryName, String categoryKey,
                                              String difficulty) {
        PackageFragment fragment = new PackageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY_NAME, categoryName);
        args.putString(ARG_CATEGORY_KEY, categoryKey);
        args.putString(ARG_DIFFICULTY, difficulty);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            categoryName = getArguments().getString(ARG_CATEGORY_NAME);
            categoryKey = getArguments().getString(ARG_CATEGORY_KEY);
            difficulty = getArguments().getString(ARG_DIFFICULTY);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_package, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Judul mengikuti kategori yang dipilih di Home
        TextView tvCategoryTitle = view.findViewById(R.id.tvCategoryTitle);
        tvCategoryTitle.setText(categoryName);

        progressBar = view.findViewById(R.id.progressBar);
        tvMessage = view.findViewById(R.id.tvMessage);

        RecyclerView rvPackages = view.findViewById(R.id.rvPackages);
        rvPackages.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new PackageAdapter(quizPackage -> {
            // Pindah ke halaman soal dengan soal dari paket yang dipilih
            Intent intent = new Intent(requireContext(), QuizActivity.class);
            intent.putExtra("category", categoryKey);
            intent.putExtra("category_name", categoryName);
            intent.putExtra("difficulty", difficulty);
            intent.putExtra("questions_json", quizPackage.getQuestionsJson());
            startActivity(intent);
        });
        rvPackages.setAdapter(adapter);

        loadPackages();
    }

    // ===== Ambil data dari API =====
    private void loadPackages() {
        progressBar.setVisibility(View.VISIBLE);
        tvMessage.setVisibility(View.GONE);

        new Thread(() -> {
            try {
                String json = fetchQuestions();
                List<QuizPackage> packages = buildPackages(json);
                mainHandler.post(() -> showPackages(packages));
            } catch (Exception e) {
                mainHandler.post(() -> showMessage(getString(R.string.package_error)));
            }
        }).start();
    }

    private String fetchQuestions() throws IOException {
        String endpoint = "https://the-trivia-api.com/v2/questions?limit=50"
                + "&categories=" + categoryKey
                + "&difficulty=" + difficulty;

        HttpURLConnection conn = (HttpURLConnection) new URL(endpoint).openConnection();
        try {
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(10000);

            if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP " + conn.getResponseCode());
            }

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    // Kelompokkan soal berdasarkan tag pertama; satu kelompok = satu paket
    private List<QuizPackage> buildPackages(String json) throws Exception {
        JSONArray questions = new JSONArray(json);
        Map<String, JSONArray> groups = new LinkedHashMap<>();

        for (int i = 0; i < questions.length(); i++) {
            JSONObject q = questions.getJSONObject(i);
            JSONArray tags = q.optJSONArray("tags");
            String key = (tags != null && tags.length() > 0) ? tags.getString(0) : "general";

            JSONArray group = groups.get(key);
            if (group == null) {
                group = new JSONArray();
                groups.put(key, group);
            }
            group.put(q);
        }

        // Paket dengan topik terbanyak di atas
        List<Map.Entry<String, JSONArray>> entries = new ArrayList<>(groups.entrySet());
        Collections.sort(entries, (a, b) -> b.getValue().length() - a.getValue().length());

        List<QuizPackage> packages = new ArrayList<>();
        for (Map.Entry<String, JSONArray> entry : entries) {
            JSONArray quiz = takeTenQuestions(entry.getValue(), questions);
            packages.add(new QuizPackage(
                    formatTitle(entry.getKey()),
                    quiz.length(),
                    quiz.toString()));
        }
        return packages;
    }

    // Setiap kuis 10 soal: ambil dari topiknya dulu, kalau kurang tambah dari kategori yang sama
    private JSONArray takeTenQuestions(JSONArray group, JSONArray allQuestions) throws Exception {
        Set<JSONObject> picked = new LinkedHashSet<>();
        for (int i = 0; i < group.length() && picked.size() < QUESTIONS_PER_QUIZ; i++) {
            picked.add(group.getJSONObject(i));
        }
        for (int i = 0; i < allQuestions.length() && picked.size() < QUESTIONS_PER_QUIZ; i++) {
            picked.add(allQuestions.getJSONObject(i));
        }
        return new JSONArray(picked);
    }

    // "society_and_culture" -> "Society And Culture"
    private String formatTitle(String raw) {
        String[] words = raw.replace('_', ' ').split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return sb.toString();
    }

    // ===== Tampilkan hasil =====
    private void showPackages(List<QuizPackage> packages) {
        if (!isAdded()) return;
        progressBar.setVisibility(View.GONE);
        if (packages.isEmpty()) {
            showMessage(getString(R.string.package_empty));
            return;
        }
        adapter.setItems(packages);
    }

    private void showMessage(String message) {
        if (!isAdded()) return;
        progressBar.setVisibility(View.GONE);
        tvMessage.setText(message);
        tvMessage.setVisibility(View.VISIBLE);
    }
}