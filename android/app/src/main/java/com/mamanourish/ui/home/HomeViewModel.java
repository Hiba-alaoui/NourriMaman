package com.mamanourish.ui.home;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mamanourish.data.model.Food;
import com.mamanourish.data.model.FoodResponse;
import com.mamanourish.data.model.Meal;
import com.mamanourish.data.model.MealResponse;
import com.mamanourish.data.model.User;
import com.mamanourish.data.repository.FoodRepository;
import com.mamanourish.data.repository.MealRepository;
import com.mamanourish.utils.SharedPrefsHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeViewModel extends AndroidViewModel {

    private SharedPrefsHelper prefsHelper;
    private FoodRepository foodRepository;
    private MealRepository mealRepository;

    private MutableLiveData<User> user = new MutableLiveData<>();
    private MutableLiveData<String> lastMealTitle = new MutableLiveData<>();
    private MutableLiveData<String> lastMealNote = new MutableLiveData<>();
    private MutableLiveData<String> lastMealTime = new MutableLiveData<>();
    private MutableLiveData<List<Food>> recommendedFoods = new MutableLiveData<>();
    private MutableLiveData<Integer> waterCount = new MutableLiveData<>();
    private MutableLiveData<Integer> waterTarget = new MutableLiveData<>();

    public HomeViewModel(@NonNull Application application) {
        super(application);
        prefsHelper = new SharedPrefsHelper(application);
        foodRepository = new FoodRepository(application);
        mealRepository = new MealRepository(application);
    }

    public LiveData<User> getUser() { return user; }
    public LiveData<String> getLastMealTitle() { return lastMealTitle; }
    public LiveData<String> getLastMealNote() { return lastMealNote; }
    public LiveData<String> getLastMealTime() { return lastMealTime; }
    public LiveData<List<Food>> getRecommendedFoods() { return recommendedFoods; }
    public LiveData<Integer> getWaterCount() { return waterCount; }
    public LiveData<Integer> getWaterTarget() { return waterTarget; }

    public void loadDashboardData() {
        // Load user
        User currentUser = prefsHelper.getUser();
        user.setValue(currentUser);

        // Load last meal
        loadLastMeal();

        // Load recommended foods
        loadRecommendedFoods();
        
        // Load hydration
        loadHydrationData();
    }
    
    public void loadHydrationData() {
        User currentUser = prefsHelper.getUser();
        if (currentUser != null) {
            waterCount.setValue(prefsHelper.getWaterCount(currentUser.getId()));
            waterTarget.setValue(prefsHelper.getWaterTarget(currentUser.getId()));
        }
    }

    public void incrementWater() {
        User currentUser = prefsHelper.getUser();
        if (currentUser != null) {
            int userId = currentUser.getId();
            int current = prefsHelper.getWaterCount(userId);
            int target = prefsHelper.getWaterTarget(userId);
            
            if (current < target) {
                prefsHelper.setWaterCount(userId, current + 1);
                waterCount.setValue(current + 1);
            }
        }
    }

    private void loadLastMeal() {
        mealRepository.getHistory().enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Meal> meals = response.body().getData();
                    if (meals != null && !meals.isEmpty()) {
                        Meal lastMeal = meals.get(0);
                        String title = formatLastMealTitle(lastMeal);
                        lastMealTitle.setValue(title);
                        lastMealNote.setValue(lastMeal.getNotes());
                        lastMealTime.setValue(formatTime(lastMeal.getEatenAt()));
                    } else {
                        lastMealTitle.setValue("Aucun repas enregistré");
                        lastMealNote.setValue(null);
                        lastMealTime.setValue(null);
                    }
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                lastMealTitle.setValue("Aucun repas");
                lastMealNote.setValue(null);
                lastMealTime.setValue(null);
            }
        });
    }

    private String formatTime(String eatenAt) {
        if (eatenAt == null) return "";
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            SimpleDateFormat outputFormat = new SimpleDateFormat("HH:mm", Locale.US);
            Date date = inputFormat.parse(eatenAt);
            return outputFormat.format(date);
        } catch (ParseException e) {
            return "";
        }
    }

    private String formatLastMealTitle(Meal meal) {
        StringBuilder sb = new StringBuilder();
        
        // Add meal type (Petit-déjeuner, Déjeuner, etc.)
        String mealTypeText = getMealTypeText(meal.getMealType());
        sb.append(mealTypeText).append(" : ");
        
        // Get foods names
        if (meal.getFoods() != null && !meal.getFoods().isEmpty()) {
            for (int i = 0; i < meal.getFoods().size(); i++) {
                if (i > 0) sb.append(", ");
                sb.append(meal.getFoods().get(i).getName());
            }
        } else {
            sb.append("Repas");
        }
        
        return sb.toString();
    }
    
    private String getMealTypeText(String mealType) {
        if (mealType == null) return "Repas";
        switch (mealType.toLowerCase()) {
            case "breakfast":
                return "Petit-déjeuner";
            case "lunch":
                return "Déjeuner";
            case "dinner":
                return "Dîner";
            case "snack":
                return "Collation";
            default:
                return "Repas";
        }
    }

    private void loadRecommendedFoods() {
        foodRepository.getFoods("recommended", null).enqueue(new Callback<FoodResponse>() {
            @Override
            public void onResponse(Call<FoodResponse> call, Response<FoodResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    recommendedFoods.setValue(response.body().getData());
                }
            }

            @Override
            public void onFailure(Call<FoodResponse> call, Throwable t) {
                // Handle error
            }
        });
    }
}
