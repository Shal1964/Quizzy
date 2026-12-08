
package id.ac.binus.quizzy.models;

import java.util.Map;

public class TriviaTag {

    private String slug;
    private Map<String, String> label;
    private Map<String, String> description;
    private int count;

    public String getSlug() {
        return slug;
    }

    public Map<String, String> getLabel() {
        return label;
    }

    public Map<String, String> getDescription() {
        return description;
    }

    public int getCount() {
        return count;
    }

    public String getDisplayLabel() {
        if (label == null) {
            return slug;
        }

        String englishLabel = label.get("en");

        return englishLabel != null ? englishLabel : slug;
    }
}
