
package id.ac.binus.quizzy.api;

import java.util.List;

import id.ac.binus.quizzy.models.QuestionCount;
import id.ac.binus.quizzy.models.TriviaQuestion;
import id.ac.binus.quizzy.models.TriviaTag;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface TriviaApiService {

    // Mengambil daftar tag atau topik dari API
    @GET("v2/tag-registry")
    Call<List<TriviaTag>> getTagRegistry(
            @Query("language") String language,
            @Query("types") String types
    );

    // Menghitung jumlah pertanyaan berdasarkan filter
    @GET("v2/questions/count")
    Call<QuestionCount> getQuestionCount(
            @Query("categories") String categories,
            @Query("tags") String tags,
            @Query("difficulties") String difficulties,
            @Query("types") String types,
            @Query("region") String region,
            @Query("contentFilter") String contentFilter
    );

    // Mengambil daftar pertanyaan berdasarkan filter
    @GET("v2/questions")
    Call<List<TriviaQuestion>> getQuestions(
            @Query("limit") int limit,
            @Query("categories") String categories,
            @Query("tags") String tags,
            @Query("difficulties") String difficulties,
            @Query("types") String types,
            @Query("region") String region,
            @Query("contentFilter") String contentFilter
    );
}
