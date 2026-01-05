package com.mamanourish.data.network;

import com.mamanourish.data.model.AuthResponse;
import com.mamanourish.data.model.Food;
import com.mamanourish.data.model.FoodResponse;
import com.mamanourish.data.model.LoginRequest;
import com.mamanourish.data.model.Meal;
import com.mamanourish.data.model.MealRequest;
import com.mamanourish.data.model.MealResponse;
import com.mamanourish.data.model.RegisterRequest;
import com.mamanourish.data.model.User;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Auth
    @POST("auth/register")
    Call<AuthResponse> register(@Body RegisterRequest request);

    @POST("auth/login")
    Call<AuthResponse> login(@Body LoginRequest request);

    // Foods
    @GET("foods/list")
    Call<FoodResponse> getFoods(@Query("type") String type, @Query("is_halal") Boolean isHalal);

    @GET("foods/{id}")
    Call<Food> getFoodDetail(@Path("id") int id);

    // Meals
    @POST("meals/add")
    Call<MealResponse> addMeal(@Body MealRequest request);

    @GET("meals/history")
    Call<MealResponse> getMealHistory();
    
    // User
    @GET("user/profile")
    Call<User> getUserProfile();

    @retrofit2.http.PUT("user/profile")
    Call<Void> updateProfile(@retrofit2.http.Header("Authorization") String token, @Body okhttp3.RequestBody body);

    // Upload food image
    @POST("foods/{id}/upload-image")
    Call<Food> uploadFoodImage(@Path("id") int foodId, @Body okhttp3.RequestBody imageData);
}
