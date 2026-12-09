package id.ac.binus.quizzy.adapters;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.List;

import id.ac.binus.quizzy.R;

public class ResultAnswerAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_ANSWER = 1;

    public static class AnswerItem {
        public final int number;
        public final String question;
        public final String userAnswer;
        public final String correctAnswer;

        public AnswerItem(int number, String question, String userAnswer, String correctAnswer) {
            this.number = number;
            this.question = question;
            this.userAnswer = userAnswer;
            this.correctAnswer = correctAnswer;
        }
    }

    public static class Row {
        final int type;
        final boolean isCorrect;
        final String title;
        final AnswerItem item;

        private Row(int type, boolean isCorrect, String title, AnswerItem item) {
            this.type = type;
            this.isCorrect = isCorrect;
            this.title = title;
            this.item = item;
        }

        public static Row header(String title, boolean isCorrect) {
            return new Row(TYPE_HEADER, isCorrect, title, null);
        }

        public static Row answer(AnswerItem item, boolean isCorrect) {
            return new Row(TYPE_ANSWER, isCorrect, null, item);
        }
    }

    private final List<Row> rows;

    public ResultAnswerAdapter(List<Row> rows) {
        this.rows = rows;
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).type;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderHolder(inflater.inflate(R.layout.item_result_header, parent, false));
        }
        return new AnswerHolder(inflater.inflate(R.layout.item_result_answer, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Row row = rows.get(position);
        View itemView = holder.itemView;

        int accent = ContextCompat.getColor(itemView.getContext(),
                row.isCorrect ? R.color.dark_green : R.color.dark_pink);
        int light = ContextCompat.getColor(itemView.getContext(),
                row.isCorrect ? R.color.mint : R.color.pink);

        if (holder instanceof HeaderHolder) {
            HeaderHolder h = (HeaderHolder) holder;
            h.tvHeader.setText(row.title);
            h.tvHeader.setBackgroundColor(light);
            h.tvHeader.setTextColor(accent);
            return;
        }

        AnswerHolder h = (AnswerHolder) holder;
        AnswerItem item = row.item;

        h.tvQuestion.setText(item.number + ". " + item.question);
        h.tvQuestion.setTextColor(accent);
        h.tvCorrectAnswer.setText("Correct answer: " + item.correctAnswer);
        h.card.setStrokeColor(light);
        h.cardIcon.setCardBackgroundColor(row.isCorrect ? light : accent);

        if (row.isCorrect) {
            h.tvYourAnswer.setVisibility(View.GONE);
            h.ivIcon.setImageResource(R.drawable.ic_check);
            h.ivIcon.setImageTintList(ColorStateList.valueOf(accent));
        } else {
            h.tvYourAnswer.setVisibility(View.VISIBLE);
            h.tvYourAnswer.setText("Your answer: " + item.userAnswer);
            h.ivIcon.setImageResource(R.drawable.ic_close);
            h.ivIcon.setImageTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(itemView.getContext(), R.color.white)));
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    static class HeaderHolder extends RecyclerView.ViewHolder {
        TextView tvHeader;

        HeaderHolder(@NonNull View itemView) {
            super(itemView);
            tvHeader = itemView.findViewById(R.id.tv_header);
        }
    }

    static class AnswerHolder extends RecyclerView.ViewHolder {
        MaterialCardView card, cardIcon;
        TextView tvQuestion, tvYourAnswer, tvCorrectAnswer;
        ImageView ivIcon;

        AnswerHolder(@NonNull View itemView) {
            super(itemView);
            card = itemView.findViewById(R.id.card_answer);
            cardIcon = itemView.findViewById(R.id.card_icon);
            tvQuestion = itemView.findViewById(R.id.tv_item_question);
            tvYourAnswer = itemView.findViewById(R.id.tv_item_your_answer);
            tvCorrectAnswer = itemView.findViewById(R.id.tv_item_correct_answer);
            ivIcon = itemView.findViewById(R.id.iv_item_icon);
        }
    }
}