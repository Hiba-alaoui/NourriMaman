package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;

public class Food {
    @SerializedName("id")
    private int id;
    
    @SerializedName("name")
    private String name;

    @SerializedName("category")
    private String category;
    
    @SerializedName("type")
    private String type; // "recommended", "moderation", "avoid", "neutral"
    
    @SerializedName("reason")
    private String reason;
    
    @SerializedName("image_data")
    private String imageData; // base64 encoded image

    @SerializedName("is_halal")
    private boolean isHalal;

    @SerializedName("alternatives")
    private String alternatives;

    @SerializedName("nutritional_values")
    private Object nutritionalValues; // Can be JSON object or string

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getType() { return type; }
    public String getReason() { return reason; }
    public String getImageData() { return imageData; }
    public boolean isHalal() { return isHalal; }
    public String getAlternatives() { return alternatives; }
    public Object getNutritionalValues() { return nutritionalValues; }
}
