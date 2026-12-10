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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.activities.QuizActivity;
import id.ac.binus.quizzy.adapters.PackageAdapter;
import id.ac.binus.quizzy.models.QuizPackage;

public class PackageFragment extends Fragment {

    private static final String ARG_CATEGORY_NAME = "category_name";
    private static final String ARG_CATEGORY_KEY = "category_key";
    private static final String ARG_DIFFICULTY = "difficulty";
    private static final int QUESTIONS_PER_QUIZ = 10;
    private static final int API_LIMIT = 50;          // batas maksimal soal per request dari API
    private static final int MAX_REQUESTS = 15;       // batas jumlah request agar tidak terlalu lama
    private static final int MAX_PACKAGES = 30;
    private static final String BASE_URL = "https://the-trivia-api.com/v2";

    private String categoryName;
    private String categoryKey;
    private String difficulty;

    private PackageAdapter adapter;
    private ProgressBar progressBar;
    private TextView tvMessage;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public PackageFragment() {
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

        TextView tvCategoryTitle = view.findViewById(R.id.tvCategoryTitle);
        tvCategoryTitle.setText(categoryName);

        progressBar = view.findViewById(R.id.progressBar);
        tvMessage = view.findViewById(R.id.tvMessage);

        RecyclerView rvPackages = view.findViewById(R.id.rvPackages);
        rvPackages.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new PackageAdapter(quizPackage -> {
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

    private void loadPackages() {
        progressBar.setVisibility(View.VISIBLE);
        tvMessage.setVisibility(View.GONE);

        new Thread(() -> {
            try {
                List<JSONObject> questions = fetchAllQuestions();
                List<QuizPackage> packages = buildPackages(questions);
                mainHandler.post(() -> showPackages(packages));
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (isAdded()) showMessage(getString(R.string.package_error));
                });
            }
        }).start();
    }

    // Ambil soal sebanyak mungkin dari API (maks. 50 per request, urutan acak),
    // buang duplikat berdasarkan id sampai semua soal terkumpul atau batas request tercapai
    private List<JSONObject> fetchAllQuestions() throws Exception {
        int available = fetchQuestionCount();
        int target = Math.min(available, MAX_PACKAGES * QUESTIONS_PER_QUIZ);

        Map<String, JSONObject> unique = new LinkedHashMap<>();
        int staleRequests = 0;

        for (int i = 0; i < MAX_REQUESTS && unique.size() < target; i++) {
            JSONArray batch = new JSONArray(httpGet(BASE_URL + "/questions?limit="
                    + API_LIMIT + buildFilters()));

            int before = unique.size();
            for (int j = 0; j < batch.length(); j++) {
                JSONObject q = batch.getJSONObject(j);
                unique.put(q.optString("id", q.optString("question")), q);
            }

            // Berhenti jika beberapa request berturut-turut tidak menambah soal baru
            staleRequests = unique.size() == before ? staleRequests + 1 : 0;
            if (staleRequests >= 2) break;
        }
        return new ArrayList<>(unique.values());
    }

    private int fetchQuestionCount() {
        try {
            JSONObject json = new JSONObject(httpGet(BASE_URL + "/questions/count?"
                    + buildFilters().substring(1)));
            return json.optInt("count", API_LIMIT);
        } catch (Exception e) {
            return API_LIMIT;
        }
    }

    private String buildFilters() {
        StringBuilder sb = new StringBuilder("&categories=").append(categoryKey);
        if (difficulty != null && !difficulty.isEmpty() && !"any".equals(difficulty)) {
            sb.append("&difficulties=").append(difficulty);
        }
        return sb.toString();
    }

    private String httpGet(String endpoint) throws IOException {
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

    // Bagi soal menjadi unit berisi tepat 10 soal; sisa yang kurang dari 10 tidak dipakai
    private List<QuizPackage> buildPackages(List<JSONObject> questions) {
        List<QuizPackage> packages = new ArrayList<>();
        int fullPackages = questions.size() / QUESTIONS_PER_QUIZ;

        for (int p = 0; p < fullPackages; p++) {
            JSONArray quiz = new JSONArray();
            for (int i = 0; i < QUESTIONS_PER_QUIZ; i++) {
                quiz.put(questions.get(p * QUESTIONS_PER_QUIZ + i));
            }
            packages.add(new QuizPackage(
                    "Unit " + (p + 1),
                    quiz.length(),
                    quiz.toString()));
        }
        return packages;
    }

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