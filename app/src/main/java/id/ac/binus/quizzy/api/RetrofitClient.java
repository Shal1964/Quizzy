
package id.ac.binus.quizzy.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL =
            "https://the-trivia-api.com/";

    private static Retrofit retrofit;

    private RetrofitClient() {
    }

    public static synchronized TriviaApiService getApiService() {

        if (retrofit == null) {

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(
                            GsonConverterFactory.create()
                    )
                    .build();
        }

        return retrofit.create(TriviaApiService.class);
    }
}
