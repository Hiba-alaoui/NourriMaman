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
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class JournalMealAdapter extends RecyclerView.Adapter<JournalMealAdapter.MealViewHolder> {

    private List<Meal> meals = new ArrayList<>();

    public void setMeals(List<Meal> meals) {
        this.meals = meals;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MealViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_journal_meal, parent, false);
        return new MealViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MealViewHolder holder, int position) {
        holder.bind(meals.get(position));
    }

    @Override
    public int getItemCount() {
        return meals != null ? meals.size() : 0;
    }

    static class MealViewHolder extends RecyclerView.ViewHolder {
        private TextView tvMealType, tvDate, tvTime, tvFoods, tvTotalQuantity, tvNotes;

        public MealViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMealType = itemView.findViewById(R.id.tvMealType);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvFoods = itemView.findViewById(R.id.tvFoods);
            tvTotalQuantity = itemView.findViewById(R.id.tvTotalQuantity);
            tvNotes = itemView.findViewById(R.id.tvNotes);
        }

        void bind(Meal meal) {
            // Meal Type
            tvMealType.setText(getMealTypeText(meal.getMealType()));
            
            // Date & Time
            if (meal.getEatenAt() != null) {
                try {
                    // Try parsing ISO format first
                    // Replace 'T' and 'Z' if needed or parse standard ISO
                    String dateStr = meal.getEatenAt();
                    
                    // SimpleDateFormat doesn't handle microseconds (.SSSSSS) well in standard Java 7/Android
                    // We can truncate it or use a library. Or just rely on string manipulation if format is constant.
                    
                    // Robust approach: Fix the string format for parsing
                    if (dateStr.contains(".")) {
                       dateStr = dateStr.substring(0, dateStr.indexOf("."));
                    }
                    dateStr = dateStr.replace("T", " ").replace("Z", "");
                    
                    SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                    Date date = inputFormat.parse(dateStr);
                    
                    if (date != null) {
                        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()); // e.g. 08 Dec 2025
                        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault()); // e.g. 19:35
                        
                        tvDate.setText(dateFormat.format(date));
                        tvTime.setText(timeFormat.format(date));
                        tvDate.setVisibility(View.VISIBLE);
                    } else {
                        tvDate.setVisibility(View.GONE);
                        tvTime.setText(meal.getEatenAt());
                    }
                } catch (Exception e) {
                    tvDate.setVisibility(View.GONE);
                    tvTime.setText(meal.getEatenAt());
                }
            } else {
                tvDate.setVisibility(View.GONE);
                tvTime.setText("");
            }
            
            // Foods List
            StringBuilder foodNames = new StringBuilder();
            int totalQuantity = 0;
            
            if (meal.getFoods() != null && !meal.getFoods().isEmpty()) {
                for (int i = 0; i < meal.getFoods().size(); i++) {
                    if (i > 0) foodNames.append(", ");
                    Meal.FoodWithQuantity food = meal.getFoods().get(i);
                    foodNames.append(food.getName());
                    
                    // Calculate total quantity
                    if (food.getPivot() != null) {
                        totalQuantity += food.getPivot().getQuantityGrams();
                    }
                }
            } else {
                foodNames.append("Repas");
            }
            
            tvFoods.setText(foodNames.toString());
            tvTotalQuantity.setText("Total: " + totalQuantity + " g");
            
            // Notes
            if (meal.getNotes() != null && !meal.getNotes().isEmpty()) {
                tvNotes.setText(meal.getNotes());
                tvNotes.setVisibility(View.VISIBLE);
            } else {
                tvNotes.setVisibility(View.GONE);
            }
        }
        
        private String getMealTypeText(String mealType) {
            if (mealType == null) return "Repas";
            switch (mealType.toLowerCase()) {
                case "breakfast":
                    return "Petit-déjeuner";
                case "lunch":
                    return "Déjeuner";
                case "dinner":
                    return "Dîner";
                case "snack":
                    return "Collation";
                default:
                    return "Repas";
            }
        }
    }
}
