package com.mamanourish.data.repository;

import android.content.Context;

import com.mamanourish.data.model.Food;
import com.mamanourish.data.model.FoodResponse;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;

import retrofit2.Call;

public class FoodRepository {
    private ApiService apiService;

    public FoodRepository(Context context) {
        apiService = RetrofitClient.getApiService(context);
    }

    public Call<FoodResponse> getFoods(String type, Boolean isHalal) {
        return apiService.getFoods(type, isHalal);
    }

    public Call<Food> getFoodDetail(int id) {
        return apiService.getFoodDetail(id);
    }
}
