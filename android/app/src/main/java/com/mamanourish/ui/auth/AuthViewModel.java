package com.mamanourish.ui.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mamanourish.data.model.AuthResponse;
import com.mamanourish.data.repository.AuthRepository;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthViewModel extends AndroidViewModel {

    private AuthRepository repository;
    private MutableLiveData<AuthResponse> authResult = new MutableLiveData<>();
    private MutableLiveData<String> error = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public AuthViewModel(@NonNull Application application) {
        super(application);
        repository = new AuthRepository(application);
    }

    public LiveData<AuthResponse> getAuthResult() { return authResult; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void login(String email, String password) {
        isLoading.setValue(true);
        repository.login(email, password).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    authResult.setValue(response.body());
                } else {
                    String errorMsg = "Login failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            org.json.JSONObject jsonObject = new org.json.JSONObject(errorBody);
                            if (jsonObject.has("message")) {
                                errorMsg = jsonObject.getString("message");
                            }
                        } else {
                            errorMsg += ": " + response.message();
                        }
                    } catch (Exception e) {
                        errorMsg += ": " + response.message();
                    }
                    error.setValue(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue("Error: " + t.getMessage());
            }
        });
    }

    public void register(String name, String email, String password, String phone, java.util.List<String> allergies, java.util.List<String> preferences, int pregnancyMonth) {
        isLoading.setValue(true);
        repository.register(name, email, password, phone, allergies, preferences, pregnancyMonth).enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    authResult.setValue(response.body());
                } else {
                    String errorMsg = "Registration failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorBody = response.errorBody().string();
                            org.json.JSONObject jsonObject = new org.json.JSONObject(errorBody);
                            if (jsonObject.has("message")) {
                                errorMsg = jsonObject.getString("message");
                            }
                        } else {
                            errorMsg += ": " + response.message();
                        }
                    } catch (Exception e) {
                        errorMsg += ": " + response.message();
                    }
                    error.setValue(errorMsg);
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable t) {
                isLoading.setValue(false);
                error.setValue("Error: " + t.getMessage());
            }
        });
    }
}
