package com.mamanourish.data.repository;

import android.content.Context;

import com.mamanourish.data.model.MealRequest;
import com.mamanourish.data.model.MealResponse;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;

import java.util.List;

import retrofit2.Call;

public class MealRepository {
    private ApiService apiService;

    public MealRepository(Context context) {
        apiService = RetrofitClient.getApiService(context);
    }

    public Call<MealResponse> addMeal(List<MealRequest.FoodItem> foods, String mealType, String notes, String eatenAt) {
        return apiService.addMeal(new MealRequest(foods, mealType, notes, eatenAt));
    }

    public Call<MealResponse> getHistory() {
        return apiService.getMealHistory();
    }
}
