package com.mamanourish.ui.journal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mamanourish.R;
import com.mamanourish.data.model.Meal;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalAdapter extends RecyclerView.Adapter<JournalAdapter.JournalViewHolder> {

    private List<Meal> meals;

    public JournalAdapter(List<Meal> meals) {
        this.meals = meals;
    }

    public void setMeals(List<Meal> meals) {
        this.meals = meals;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public JournalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_journal_meal, parent, false);
        return new JournalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JournalViewHolder holder, int position) {
        holder.bind(meals.get(position));
    }

    @Override
    public int getItemCount() {
        return meals != null ? meals.size() : 0;
    }

    static class JournalViewHolder extends RecyclerView.ViewHolder {
        private TextView tvFoodName, tvTime;

        public JournalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvTime = itemView.findViewById(R.id.tvTime);
        }

        void bind(Meal meal) {
            // Get food names from foods list
            StringBuilder foodNames = new StringBuilder();
            if (meal.getFoods() != null && !meal.getFoods().isEmpty()) {
                for (int i = 0; i < meal.getFoods().size(); i++) {
                    if (i > 0) foodNames.append(", ");
                    foodNames.append(meal.getFoods().get(i).getName());
                }
            } else {
                foodNames.append("Repas");
            }
            
            tvFoodName.setText(foodNames.toString());
            
            // Format time
            try {
                SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
                Date date = inputFormat.parse(meal.getEatenAt());
                if (date != null) {
                    tvTime.setText(outputFormat.format(date));
                }
            } catch (Exception e) {
                tvTime.setText("");
            }
        }
    }
}
