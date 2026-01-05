package com.mamanourish.ui.journal;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.mamanourish.R;
import com.mamanourish.data.model.Meal;
import com.mamanourish.data.model.MealResponse;
import com.mamanourish.data.repository.MealRepository;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class JournalFragment extends Fragment {

    private RecyclerView rvMeals;
    private LinearLayout layoutEmpty;
    private ChipGroup chipGroupFilter;
    private Chip chipAll, chipBreakfast, chipLunch, chipDinner, chipSnack;
    
    private JournalMealAdapter adapter;
    private MealRepository mealRepository;
    private List<Meal> allMeals = new ArrayList<>();
    private String currentFilter = "all";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_journal, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        mealRepository = new MealRepository(requireContext());
        
        initViews(view);
        setupRecyclerView();
        setupFilterChips();
        loadMeals();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload meals when returning to this screen
        loadMeals();
    }

    private void initViews(View view) {
        rvMeals = view.findViewById(R.id.rvMeals);
        layoutEmpty = view.findViewById(R.id.layoutEmpty);
        chipGroupFilter = view.findViewById(R.id.chipGroupFilter);
        chipAll = view.findViewById(R.id.chipAll);
        chipBreakfast = view.findViewById(R.id.chipBreakfast);
        chipLunch = view.findViewById(R.id.chipLunch);
        chipDinner = view.findViewById(R.id.chipDinner);
        chipSnack = view.findViewById(R.id.chipSnack);
    }

    private void setupRecyclerView() {
        adapter = new JournalMealAdapter();
        rvMeals.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMeals.setAdapter(adapter);
    }

    private void setupFilterChips() {
        chipGroupFilter.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipAll) {
                currentFilter = "all";
            } else if (checkedId == R.id.chipBreakfast) {
                currentFilter = "breakfast";
            } else if (checkedId == R.id.chipLunch) {
                currentFilter = "lunch";
            } else if (checkedId == R.id.chipDinner) {
                currentFilter = "dinner";
            } else if (checkedId == R.id.chipSnack) {
                currentFilter = "snack";
            } else {
                currentFilter = "all";
            }
            applyFilter();
        });
    }

    private void loadMeals() {
        mealRepository.getHistory().enqueue(new Callback<MealResponse>() {
            @Override
            public void onResponse(Call<MealResponse> call, Response<MealResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    allMeals = response.body().getData();
                    applyFilter();
                } else {
                    showEmpty();
                }
            }

            @Override
            public void onFailure(Call<MealResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Erreur de chargement", Toast.LENGTH_SHORT).show();
                showEmpty();
            }
        });
    }

    private void applyFilter() {
        List<Meal> filteredMeals = new ArrayList<>();
        
        if (currentFilter.equals("all")) {
            filteredMeals = allMeals;
        } else {
            for (Meal meal : allMeals) {
                if (meal.getMealType() != null && meal.getMealType().equalsIgnoreCase(currentFilter)) {
                    filteredMeals.add(meal);
                }
            }
        }
        
        if (filteredMeals.isEmpty()) {
            showEmpty();
        } else {
            showMeals(filteredMeals);
        }
    }

    private void showMeals(List<Meal> meals) {
        adapter.setMeals(meals);
        rvMeals.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);
    }

    private void showEmpty() {
        rvMeals.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
    }
}
