package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MealRequest {
    
    public static class FoodItem {
        @SerializedName("food_id")
        private int foodId;
        
        @SerializedName("quantity_grams")
        private int quantityGrams;
        
        public FoodItem(int foodId, int quantityGrams) {
            this.foodId = foodId;
            this.quantityGrams = quantityGrams;
        }
    }
    
    @SerializedName("foods")
    private List<FoodItem> foods;
    
    @SerializedName("meal_type")
    private String mealType;
    
    @SerializedName("notes")
    private String notes;
    
    @SerializedName("eaten_at")
    private String eatenAt;

    public MealRequest(List<FoodItem> foods, String mealType, String notes, String eatenAt) {
        this.foods = foods;
        this.mealType = mealType;
        this.notes = notes;
        this.eatenAt = eatenAt;
    }
}
