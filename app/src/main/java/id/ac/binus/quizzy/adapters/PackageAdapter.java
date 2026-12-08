package id.ac.binus.quizzy.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import id.ac.binus.quizzy.R;
import id.ac.binus.quizzy.models.QuizPackage;

public class PackageAdapter extends RecyclerView.Adapter<PackageAdapter.ViewHolder> {

    public interface OnPackageClickListener {
        void onPackageClick(QuizPackage quizPackage);
    }

    private final List<QuizPackage> items = new ArrayList<>();
    private final OnPackageClickListener listener;

    public PackageAdapter(OnPackageClickListener listener) {
        this.listener = listener;
    }

    // Panggil ini setiap kali data dari API datang
    public void setItems(List<QuizPackage> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_package, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuizPackage item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvQuestionCount.setText(String.valueOf(item.getQuestionCount()));
        holder.itemView.setOnClickListener(v -> listener.onPackageClick(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvTitle;
        final TextView tvQuestionCount;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvPackageTitle);
            tvQuestionCount = itemView.findViewById(R.id.tvQuestionCount);
        }
    }
}