package com.mamanourish.ui.profile;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mamanourish.R;
import com.mamanourish.data.model.User;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private SharedPrefsHelper prefsHelper;
    private TextView tvName, tvEmail, tvMealsCount, tvBabyAge;
    private Button btnLogout;
    private com.mamanourish.data.repository.MealRepository mealRepository;
    private ApiService apiService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        prefsHelper = new SharedPrefsHelper(requireContext());
        mealRepository = new com.mamanourish.data.repository.MealRepository(requireContext());
        apiService = RetrofitClient.getApiService(requireContext());
        
        tvName = view.findViewById(R.id.tvName);
        tvEmail = view.findViewById(R.id.tvEmail);

        tvMealsCount = view.findViewById(R.id.tvMealsCount);
        tvBabyAge = view.findViewById(R.id.tvBabyAge);
        
        btnLogout = view.findViewById(R.id.btnLogout);

        loadUserData();
        loadStats();
        fetchUserProfile(); // Fetch fresh data


        btnLogout.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).onLogout();
        });
    }

    private void fetchUserProfile() {
        apiService.getUserProfile().enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful() && response.body() != null) {
                    User user = response.body();
                    prefsHelper.saveUser(user); // Update local cache
                    loadUserData(); // Refresh UI
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                // Silently fail or show toast if needed, UI will show cached data
            }
        });
    }

    private void loadUserData() {
        User user = prefsHelper.getUser();
        if (user != null) {
            tvName.setText(user.getName());
            tvEmail.setText(user.getEmail());
            
            Integer month = user.getPregnancyMonth();
            String status;
            if (month != null) {
                status = month + " mois";
            } else {
                status = "Mois inconnu";
            }
            tvBabyAge.setText(status);
        }
    }

    private void loadStats() {


        // Meals Count
        mealRepository.getHistory().enqueue(new Callback<com.mamanourish.data.model.MealResponse>() {
            @Override
            public void onResponse(Call<com.mamanourish.data.model.MealResponse> call, Response<com.mamanourish.data.model.MealResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().getData() != null) {
                    int count = response.body().getData().size();
                    tvMealsCount.setText(String.valueOf(count));
                } else {
                    tvMealsCount.setText("0");
                }
            }

            @Override
            public void onFailure(Call<com.mamanourish.data.model.MealResponse> call, Throwable t) {
                tvMealsCount.setText("-");
            }
        });
    }
}
