package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class FoodResponse {
    @SerializedName("data")
    private List<Food> data;

    public List<Food> getData() { return data; }
}
