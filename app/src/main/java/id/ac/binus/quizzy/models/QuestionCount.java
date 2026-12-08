
package id.ac.binus.quizzy.models;

import com.google.gson.annotations.SerializedName;

public class QuestionCount {

    @SerializedName("count")
    private int count;

    public int getCount() {
        return count;
    }
}
