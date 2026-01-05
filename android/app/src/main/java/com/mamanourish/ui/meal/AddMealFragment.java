package com.mamanourish.ui.meal;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.mamanourish.R;
import com.mamanourish.data.model.Food;
import com.mamanourish.data.model.FoodResponse;
import com.mamanourish.data.model.MealRequest;
import com.mamanourish.data.model.MealResponse;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;
import com.mamanourish.data.repository.MealRepository;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.ui.food.FoodAdapter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddMealFragment extends Fragment {

    private ChipGroup chipGroupMealType;
    private TextView tvTime;
    private EditText etSearchFood, etNotes;
    private RecyclerView rvSelectedFoods, rvFoodResults;
    private Button btnSave, btnCancel;
    private ImageButton btnBack;

    private SelectedFoodAdapter selectedFoodAdapter;
    private FoodAdapter foodSearchAdapter;
    private MealRepository mealRepository;
    private ApiService apiService;

    private Calendar selectedTime;
    private String selectedMealType = "lunch";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_meal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mealRepository = new MealRepository(requireContext());
        apiService = RetrofitClient.getApiService(requireContext());
        selectedTime = Calendar.getInstance();

        initViews(view);
        setupAdapters();
        setupListeners();
    }

    private void initViews(View view) {
        chipGroupMealType = view.findViewById(R.id.chipGroupMealType);
        tvTime = view.findViewById(R.id.tvTime);
        etSearchFood = view.findViewById(R.id.etSearchFood);
        etNotes = view.findViewById(R.id.etNotes);
        rvSelectedFoods = view.findViewById(R.id.rvSelectedFoods);
        rvFoodResults = view.findViewById(R.id.rvFoodResults);
        btnSave = view.findViewById(R.id.btnSave);
        btnCancel = view.findViewById(R.id.btnCancel);
        btnBack = view.findViewById(R.id.btnBack);

        // Set current time
        updateTimeDisplay();
    }

    private void setupAdapters() {
        // Selected foods adapter
        selectedFoodAdapter = new SelectedFoodAdapter(food -> {
            // Food removed callback
        });
        rvSelectedFoods.setLayoutManager(new LinearLayoutManager(getContext()));
        rvSelectedFoods.setAdapter(selectedFoodAdapter);

        // Food search results adapter
        foodSearchAdapter = new FoodAdapter();
        foodSearchAdapter.setOnItemClickListener(food -> {
            selectedFoodAdapter.addFood(food);
            etSearchFood.setText("");
            rvFoodResults.setVisibility(View.GONE);
        });
        rvFoodResults.setLayoutManager(new LinearLayoutManager(getContext()));
        rvFoodResults.setAdapter(foodSearchAdapter);
    }

    private void setupListeners() {
        // Back button
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });

        // Meal type chips
        chipGroupMealType.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipBreakfast) {
                selectedMealType = "breakfast";
            } else if (checkedId == R.id.chipLunch) {
                selectedMealType = "lunch";
            } else if (checkedId == R.id.chipDinner) {
                selectedMealType = "dinner";
            } else if (checkedId == R.id.chipSnack) {
                selectedMealType = "snack";
            }
        });

        // Time picker
        tvTime.setOnClickListener(v -> showTimePicker());

        // Food search
        etSearchFood.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 0) {
                    searchFoods(s.toString());
                } else {
                    rvFoodResults.setVisibility(View.GONE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Save button
        btnSave.setOnClickListener(v -> saveMeal());

        // Cancel button
        btnCancel.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
    }

    private void showTimePicker() {
        int hour = selectedTime.get(Calendar.HOUR_OF_DAY);
        int minute = selectedTime.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(
                requireContext(),
                (view, hourOfDay, minuteOfHour) -> {
                    selectedTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedTime.set(Calendar.MINUTE, minuteOfHour);
                    updateTimeDisplay();
                },
                hour,
                minute,
                true
        );
        timePickerDialog.show();
    }

    private void updateTimeDisplay() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        tvTime.setText(sdf.format(selectedTime.getTime()));
    }

    private void searchFoods(String query) {
        apiService.getFoods(null, null).enqueue(new Callback<FoodResponse>() {
            @Override
            public void onResponse(Call<FoodResponse> call, Response<FoodResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Food> allFoods = response.body().getData();
                    // Filter by query
                    List<Food> filtered = new java.util.ArrayList<>();
                    for (Food food : allFoods) {
                        if (food.getName().toLowerCase().contains(query.toLowerCase())) {
                            filtered.add(food);
                        }
                    }
                    foodSearchAdapter.submitList(filtered);
                    rvFoodResults.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<FoodResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur de recherche", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveMeal() {
        List<Food> selectedFoods = selectedFoodAdapter.getSelectedFoods();
        
        if (selectedFoods.isEmpty()) {
            Toast.makeText(getContext(), "Veuillez sélectionner au moins un aliment", Toast.LENGTH_SHORT).show();
            return;
        }

        String notes = etNotes.getText().toString();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String eatenAt = sdf.format(selectedTime.getTime());

        // Build foods list with quantities
        List<MealRequest.FoodItem> foodItems = new ArrayList<>();
        for (Food food : selectedFoods) {
            int quantity = selectedFoodAdapter.getQuantity(food.getId());
            foodItems.add(new MealRequest.FoodItem(food.getId(), quantity));
        }

        // Save meal with all foods in one request
        mealRepository.addMeal(
                foodItems,
                selectedMealType,
                notes,
                eatenAt
        ).enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(getContext(), "Repas enregistré !", Toast.LENGTH_SHORT).show();
                    if (getActivity() != null) {
                        getActivity().onBackPressed();
                    }
                } else {
                    Toast.makeText(getContext(), "Erreur d'enregistrement", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
