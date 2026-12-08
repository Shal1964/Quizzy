
package id.ac.binus.quizzy.api;

import java.util.List;

import id.ac.binus.quizzy.models.TriviaQuestion;

import retrofit2.Call;
import retrofit2.Callback;

public class TriviaRepository {

    private final TriviaApiService apiService;

    public TriviaRepository() {
        apiService = RetrofitClient.getApiService();
    }

    // Mengambil soal berdasarkan kategori dan difficulty
    public void getQuestions(
            int limit,
            String category,
            String difficulty,
            Callback<List<TriviaQuestion>> callback
    ) {

        Call<List<TriviaQuestion>> call = apiService.getQuestions(
                limit,
                category,
                null,
                difficulty,
                "text_choice",
                null,
                "family"
        );

        call.enqueue(callback);
    }
}
