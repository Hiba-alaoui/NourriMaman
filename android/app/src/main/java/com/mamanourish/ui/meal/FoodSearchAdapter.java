package com.mamanourish.ui.meal;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.mamanourish.R;
import com.mamanourish.data.model.Food;

import java.util.ArrayList;
import java.util.List;

public class FoodSearchAdapter extends RecyclerView.Adapter<FoodSearchAdapter.ViewHolder> {

    private List<Food> foods = new ArrayList<>();
    private OnFoodAddListener listener;

    public interface OnFoodAddListener {
        void onFoodAdd(Food food);
    }

    public void setOnFoodAddListener(OnFoodAddListener listener) {
        this.listener = listener;
    }

    public void setFoods(List<Food> foods) {
        this.foods = foods != null ? foods : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_food_search, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(foods.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return foods.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivFoodIcon;
        TextView tvFoodName, tvCalories;
        MaterialButton btnAdd;

        ViewHolder(View itemView) {
            super(itemView);
            ivFoodIcon = itemView.findViewById(R.id.ivFoodIcon);
            tvFoodName = itemView.findViewById(R.id.tvFoodName);
            tvCalories = itemView.findViewById(R.id.tvCalories);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }

        void bind(Food food, OnFoodAddListener listener) {
            tvFoodName.setText(food.getName());
            tvCalories.setText(""); // Placeholder for calories

            // Afficher l'image base64 ou placeholder
            if (food.getImageData() != null && !food.getImageData().isEmpty()) {
                try {
                    // Extraire les données base64
                    String base64Data = food.getImageData();
                    if (base64Data.contains(",")) {
                        base64Data = base64Data.split(",")[1];
                    }
                    
                    // Décoder base64 en bitmap
                    byte[] decodedBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT);
                    android.graphics.Bitmap bitmap = android.graphics.BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                    ivFoodIcon.setImageBitmap(bitmap);
                } catch (Exception e) {
                    ivFoodIcon.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                ivFoodIcon.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            btnAdd.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onFoodAdd(food);
                }
            });
        }
    }
}
