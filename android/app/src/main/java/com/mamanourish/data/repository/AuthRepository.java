package com.mamanourish.data.repository;

import android.content.Context;

import com.mamanourish.data.model.AuthResponse;
import com.mamanourish.data.model.LoginRequest;
import com.mamanourish.data.model.RegisterRequest;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;

import retrofit2.Call;

public class AuthRepository {
    private ApiService apiService;

    public AuthRepository(Context context) {
        apiService = RetrofitClient.getApiService(context);
    }

    public Call<AuthResponse> login(String email, String password) {
        return apiService.login(new LoginRequest(email, password));
    }

    public Call<AuthResponse> register(String name, String email, String password, String phone, java.util.List<String> allergies, java.util.List<String> preferences, int pregnancyMonth) {
        return apiService.register(new RegisterRequest(name, email, password, phone, allergies, preferences, pregnancyMonth));
    }
}
