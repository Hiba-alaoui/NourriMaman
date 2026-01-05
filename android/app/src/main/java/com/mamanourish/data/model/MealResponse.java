package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MealResponse {
    @SerializedName("data")
    private List<Meal> data;

    public List<Meal> getData() { return data; }
}
