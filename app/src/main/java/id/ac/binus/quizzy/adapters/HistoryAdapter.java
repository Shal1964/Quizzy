package id.ac.binus.quizzy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.models.QuizHistory;

public class HistoryAdapter
        extends RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder> {

    private final List<QuizHistory> historyList;
    private final OnHistoryClickListener listener;

    // Interface untuk menangani klik card
    public interface OnHistoryClickListener {
        void onHistoryClick(QuizHistory history);
    }

    // Constructor
    public HistoryAdapter(
            List<QuizHistory> historyList,
            OnHistoryClickListener listener
    ) {
        this.historyList = new ArrayList<>();

        if (historyList != null) {
            this.historyList.addAll(historyList);
        }

        this.listener = listener;
    }

    // Membuat tampilan setiap card
    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);

        return new HistoryViewHolder(view);
    }

    // Menghubungkan data SQLite ke card
    @Override
    public void onBindViewHolder(
            @NonNull HistoryViewHolder holder,
            int position
    ) {
        QuizHistory history = historyList.get(position);
        holder.bind(history, listener);
    }

    // Jumlah card yang ditampilkan
    @Override
    public int getItemCount() {
        return historyList.size();
    }

    // Memperbarui daftar riwayat
    public void updateData(List<QuizHistory> newHistoryList) {
        historyList.clear();

        if (newHistoryList != null) {
            historyList.addAll(newHistoryList);
        }

        notifyDataSetChanged();
    }

    // ViewHolder
    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final MaterialCardView cardHistory;
        private final TextView tvHistoryCategory;
        private final TextView tvHistoryScore;

        public HistoryViewHolder(@NonNull View itemView) {
            super(itemView);

            cardHistory = (MaterialCardView) itemView;
            tvHistoryCategory =
                    itemView.findViewById(R.id.tvHistoryCategory);
            tvHistoryScore =
                    itemView.findViewById(R.id.tvHistoryScore);
        }

        public void bind(
                QuizHistory history,
                OnHistoryClickListener listener
        ) {
            // Menampilkan nama kategori
            tvHistoryCategory.setText(
                    formatCategory(history.getCategory())
            );

            tvHistoryScore.setText(
                    history.getCorrectCount() + "/" + history.getTotal()
            );

            // Ketika card diklik
            cardHistory.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onHistoryClick(history);
                }
            });
        }

        // Mengubah category slug menjadi nama yang mudah dibaca
        private String formatCategory(String category) {

            if (category == null || category.trim().isEmpty()) {
                return "Unknown";
            }

            switch (category.toLowerCase()) {
                case "general_knowledge":
                    return "General Knowledge";

                case "arts_and_literature":
                    return "Arts & Literature";

                case "film_and_tv":
                    return "Film & TV";

                case "food_and_drink":
                    return "Food & Drink";

                case "society_and_culture":
                    return "Society & Culture";

                case "sport_and_leisure":
                    return "Sports";

                default:
                    String[] words = category.replace("_", " ").split(" ");
                    StringBuilder result = new StringBuilder();

                    for (String word : words) {
                        if (!word.isEmpty()) {
                            result.append(
                                    word.substring(0, 1).toUpperCase()
                            ).append(
                                    word.substring(1).toLowerCase()
                            ).append(" ");
                        }
                    }

                    return result.toString().trim();
            }
        }
    }
}
