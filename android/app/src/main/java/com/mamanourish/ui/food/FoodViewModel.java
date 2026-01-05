package com.mamanourish.ui.food;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mamanourish.data.model.Food;
import com.mamanourish.data.model.FoodResponse;
import com.mamanourish.data.repository.FoodRepository;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FoodViewModel extends AndroidViewModel {

    private FoodRepository repository;
    private MutableLiveData<List<Food>> foods = new MutableLiveData<>();
    private MutableLiveData<String> error = new MutableLiveData<>();
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    public FoodViewModel(@NonNull Application application) {
        super(application);
        repository = new FoodRepository(application);
    }

    public LiveData<List<Food>> getFoods() { return foods; }
    public LiveData<String> getError() { return error; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    public void loadFoods(String type, Boolean isHalal) {
        isLoading.setValue(true);
        repository.getFoods(type, isHalal).enqueue(new Callback<FoodResponse>() {
            @Override
            public void onResponse(Call<FoodResponse> call, Response<FoodResponse> response) {
                isLoading.setValue(false);
                if (response.isSuccessful() && response.body() != null) {
                    foods.setValue(response.body().getData());
                } else {
                    error.setValue("Failed to load foods");
                }
            }

            @Override
            public void onFailure(Call<FoodResponse> call, Throwable t) {
                isLoading.setValue(false);
                String errorMsg = "Error loading foods: " + t.getMessage();
                error.setValue(errorMsg);
                android.util.Log.e("FoodViewModel", errorMsg, t);
            }
        });
    }
}
