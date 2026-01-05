package com.mamanourish.ui.food;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.mamanourish.R;
import com.mamanourish.data.model.Food;

public class FoodAdapter extends ListAdapter<Food, FoodAdapter.FoodViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Food food);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public FoodAdapter() {
        super(new DiffUtil.ItemCallback<Food>() {
            @Override
            public boolean areItemsTheSame(@NonNull Food oldItem, @NonNull Food newItem) {
                return oldItem.getId() == newItem.getId();
            }

            @Override
            public boolean areContentsTheSame(@NonNull Food oldItem, @NonNull Food newItem) {
                return oldItem.getName().equals(newItem.getName());
            }
        });
    }

    @NonNull
    @Override
    public FoodViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_food, parent, false);
        return new FoodViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FoodViewHolder holder, int position) {
        holder.bind(getItem(position), listener);
    }

    static class FoodViewHolder extends RecyclerView.ViewHolder {
        private TextView tvName, tvReason, tvBadge;
        private ImageView ivImage;

        public FoodViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvFoodName);
            tvReason = itemView.findViewById(R.id.tvFoodReason);
            tvBadge = itemView.findViewById(R.id.tvBadge);
            ivImage = itemView.findViewById(R.id.ivFoodImage);
        }

        public void bind(Food food, OnItemClickListener listener) {
            tvName.setText(food.getName());
            tvReason.setText(food.getReason());

            if ("recommended".equals(food.getType())) {
                tvBadge.setText("Recommandé");
                tvBadge.setBackgroundColor(itemView.getContext().getResources().getColor(R.color.sage_green));
                tvBadge.setVisibility(View.VISIBLE);
            } else if ("moderation".equals(food.getType())) {
                tvBadge.setText("Avec Modération");
                tvBadge.setBackgroundColor(itemView.getContext().getResources().getColor(android.R.color.holo_orange_dark));
                tvBadge.setVisibility(View.VISIBLE);
            } else if ("avoid".equals(food.getType())) {
                tvBadge.setText("À éviter");
                tvBadge.setBackgroundColor(itemView.getContext().getResources().getColor(R.color.error_red));
                tvBadge.setVisibility(View.VISIBLE);
            } else {
                tvBadge.setVisibility(View.GONE);
            }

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
                    ivImage.setImageBitmap(bitmap);
                } catch (Exception e) {
                    android.util.Log.e("FoodAdapter", "Error decoding base64 image for: " + food.getName(), e);
                    ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            } else {
                ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(food);
                }
            });
        }
    }
}
