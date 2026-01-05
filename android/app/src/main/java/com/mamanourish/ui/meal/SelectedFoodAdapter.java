package com.mamanourish.ui.meal;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.mamanourish.R;
import com.mamanourish.data.model.Food;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SelectedFoodAdapter extends RecyclerView.Adapter<SelectedFoodAdapter.ViewHolder> {

    private List<Food> selectedFoods = new ArrayList<>();
    private Map<Integer, Integer> quantities = new HashMap<>(); // food_id -> quantity
    private OnFoodRemovedListener listener;

    public interface OnFoodRemovedListener {
        void onFoodRemoved(Food food);
    }

    public SelectedFoodAdapter(OnFoodRemovedListener listener) {
        this.listener = listener;
    }

    public void setSelectedFoods(List<Food> foods) {
        this.selectedFoods = foods;
        notifyDataSetChanged();
    }

    public void addFood(Food food) {
        if (!selectedFoods.contains(food)) {
            selectedFoods.add(food);
            quantities.put(food.getId(), 100); // Default 100g
            notifyItemInserted(selectedFoods.size() - 1);
        }
    }

    public void removeFood(int position) {
        if (position >= 0 && position < selectedFoods.size()) {
            Food removed = selectedFoods.remove(position);
            quantities.remove(removed.getId());
            notifyItemRemoved(position);
            if (listener != null) {
                listener.onFoodRemoved(removed);
            }
        }
    }

    public List<Food> getSelectedFoods() {
        return selectedFoods;
    }

    public int getQuantity(int foodId) {
        return quantities.getOrDefault(foodId, 100);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_selected_food, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Food food = selectedFoods.get(position);
        holder.bind(food, position);
    }

    @Override
    public int getItemCount() {
        return selectedFoods.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFoodName;
        TextView tvCalories;
        EditText etQuantity;
        ImageButton btnRemove;

        ViewHolder(View itemView) {
            super(itemView);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            etQuantity = itemView.findViewById(R.id.etQuantity);
            btnRemove = itemView.findViewById(R.id.btnRemove);
        }

        void bind(Food food, int position) {
            tvFoodName.setText(food.getName());
            tvCalories.setText(food.getCategory() != null ? food.getCategory() : "");
            
            int currentQuantity = quantities.getOrDefault(food.getId(), 100);
            etQuantity.setText(String.valueOf(currentQuantity));
            
            // Update quantity when user types
            etQuantity.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (s.length() > 0) {
                        try {
                            int qty = Integer.parseInt(s.toString());
                            quantities.put(food.getId(), qty);
                        } catch (NumberFormatException e) {
                            quantities.put(food.getId(), 100);
                        }
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
            
            btnRemove.setOnClickListener(v -> removeFood(position));
        }
    }
}
