package com.mamanourish.ui.food;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.mamanourish.R;
import com.mamanourish.data.model.Food;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.ui.food.FoodDetailFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FoodListFragment extends Fragment {

    private FoodViewModel viewModel;
    private FoodAdapter adapter;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private EditText etSearch;
    private Chip chipRecommended, chipAvoid, chipHalal, chipModeration, chipVegetarian;
    private List<Food> allFoods = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_food_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(FoodViewModel.class);
        recyclerView = view.findViewById(R.id.rvFoods);
        progressBar = view.findViewById(R.id.progressBar);
        etSearch = view.findViewById(R.id.etSearch);
        
        chipRecommended = view.findViewById(R.id.chipRecommended);
        chipAvoid = view.findViewById(R.id.chipAvoid);
        chipHalal = view.findViewById(R.id.chipHalal);
        chipModeration = view.findViewById(R.id.chipModeration);
        chipVegetarian = view.findViewById(R.id.chipVegetarian);

        adapter = new FoodAdapter();
        adapter.setOnItemClickListener(food -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadFragment(FoodDetailFragment.newInstance(food.getId()), true);
            }
        });
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        setupFilterListeners();

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        observeViewModel();
        // Load all foods initially
        viewModel.loadFoods(null, null);
    }

    private void setupFilterListeners() {
        View.OnClickListener listener = v -> applyFilters();
        chipRecommended.setOnClickListener(listener);
        chipAvoid.setOnClickListener(listener);
        chipHalal.setOnClickListener(listener);
        chipModeration.setOnClickListener(listener);
        chipVegetarian.setOnClickListener(listener);
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading ->
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE));

        viewModel.getFoods().observe(getViewLifecycleOwner(), foods -> {
            if (foods != null) {
                allFoods = new ArrayList<>(foods);
                applyFilters(); // Apply filters immediately after loading
            }
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                android.widget.Toast.makeText(getContext(), error, android.widget.Toast.LENGTH_LONG).show();
            }
        });
    }

    private void applyFilters() {
        String query = etSearch.getText().toString().toLowerCase().trim();
        boolean showRecommended = chipRecommended.isChecked();
        boolean showAvoid = chipAvoid.isChecked();
        boolean showHalal = chipHalal.isChecked();
        boolean showModeration = chipModeration.isChecked();
        boolean showVegetarian = chipVegetarian.isChecked();

        List<Food> filtered = allFoods.stream()
                .filter(food -> {
                    // Search filter
                    if (!query.isEmpty() && !food.getName().toLowerCase().contains(query)) {
                        return false;
                    }

                    // Type filter (Recommended/Avoid/Moderation)
                    // If any type filter is selected, we check if the food matches ONE of them
                    boolean typeFilterActive = showRecommended || showAvoid || showModeration;
                    if (typeFilterActive) {
                        boolean matchesType = false;
                        if (showRecommended && "recommended".equals(food.getType())) matchesType = true;
                        if (showAvoid && "avoid".equals(food.getType())) matchesType = true;
                        if (showModeration && "moderation".equals(food.getType())) matchesType = true;
                        
                        if (!matchesType) return false;
                    }

                    // Dietary filter (Halal)
                    if (showHalal && !food.isHalal()) return false;

                    // Vegetarian Filter (Exclude meat and fish)
                    if (showVegetarian) {
                        String cat = food.getCategory();
                        if (cat != null) {
                            if (cat.equals("meat") || cat.equals("fish")) return false;
                        }
                    }

                    return true;
                })
                .collect(Collectors.toList());

        adapter.submitList(filtered);
    }
}
