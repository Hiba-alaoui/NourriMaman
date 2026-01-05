package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Meal {
    @SerializedName("id")
    private int id;
    
    @SerializedName("user_id")
    private int userId;
    
    @SerializedName("meal_type")
    private String mealType;
    
    @SerializedName("notes")
    private String notes;
    
    @SerializedName("eaten_at")
    private String eatenAt;
    
    @SerializedName("foods")
    private List<FoodWithQuantity> foods;
    
    public static class FoodWithQuantity {
        @SerializedName("id")
        private int id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("category")
        private String category;
        
        @SerializedName("pivot")
        private Pivot pivot;
        
        public static class Pivot {
            @SerializedName("quantity_grams")
            private int quantityGrams;
            
            public int getQuantityGrams() { return quantityGrams; }
        }
        
        public int getId() { return id; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public Pivot getPivot() { return pivot; }
    }
    
    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getMealType() { return mealType; }
    public String getNotes() { return notes; }
    public String getEatenAt() { return eatenAt; }
    public List<FoodWithQuantity> getFoods() { return foods; }
}
