package com.mamanourish.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mamanourish.R;
import com.mamanourish.ui.food.FoodAdapter;
import com.mamanourish.ui.food.FoodListFragment;
import com.mamanourish.ui.MainActivity;

public class HomeFragment extends Fragment {

    private HomeViewModel viewModel;
    private TextView tvWelcome, tvDate, tvMealName, tvMealTime, tvMealNote, tvSeeAll, tvNoMeals;
    private TextView tvWaterCount;
    private View layoutMealContent, cardReminder;
    private RecyclerView rvRecommendations;
    private ProgressBar pbWater;
    private FoodAdapter foodAdapter;
    private Button btnAddMeal;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        tvWelcome = view.findViewById(R.id.tvWelcome);
        tvMealName = view.findViewById(R.id.tvMealName);
        tvMealTime = view.findViewById(R.id.tvMealTime);
        tvMealNote = view.findViewById(R.id.tvMealNote);
        tvNoMeals = view.findViewById(R.id.tvNoMeals);
        layoutMealContent = view.findViewById(R.id.layoutMealContent);
        tvSeeAll = view.findViewById(R.id.tvSeeAll);
        rvRecommendations = view.findViewById(R.id.rvRecommendations);
        btnAddMeal = view.findViewById(R.id.btnAddMeal);
        
        // Hydration UI
        tvWaterCount = view.findViewById(R.id.tvWaterCount);
        pbWater = view.findViewById(R.id.pbWater);
        cardReminder = view.findViewById(R.id.cardReminder);
        tvDate = view.findViewById(R.id.tvDate); // Bind TextView

        // Set current date
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("EEEE, d MMMM yyyy", java.util.Locale.FRANCE);
        String currentDate = dateFormat.format(new java.util.Date());
        // Capitalize first letter
        if (currentDate != null && currentDate.length() > 0) {
            currentDate = currentDate.substring(0, 1).toUpperCase() + currentDate.substring(1);
        }
        tvDate.setText(currentDate);

        foodAdapter = new FoodAdapter();
        rvRecommendations.setLayoutManager(new LinearLayoutManager(getContext())); // Vertical by default
        rvRecommendations.setNestedScrollingEnabled(false); // Allow full list to show inside NestedScrollView
        rvRecommendations.setAdapter(foodAdapter);

        // Add Meal button
        btnAddMeal.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadFragment(new com.mamanourish.ui.meal.AddMealFragment(), true);
            }
        });
        
        cardReminder.setOnClickListener(v -> {
            viewModel.incrementWater();
            Toast.makeText(getContext(), "+1 verre d'eau ! 💧", Toast.LENGTH_SHORT).show();
        });
        
        tvSeeAll.setOnClickListener(v -> {
            // Navigate to FoodListFragment with recommended filter
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).loadFragment(new FoodListFragment());
            }
        });

        observeViewModel();
        viewModel.loadDashboardData();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Reload data when returning to this screen
        viewModel.loadDashboardData();
    }

    private void observeViewModel() {
        viewModel.getUser().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                tvWelcome.setText(getString(R.string.home_greeting, user.getName()));
            }
        });

        viewModel.getLastMealTitle().observe(getViewLifecycleOwner(), title -> {
            if (title != null && !title.equals("Aucun repas enregistré") && !title.equals("Aucun repas")) {
                // Show meal content
                tvMealName.setText(title);
                layoutMealContent.setVisibility(View.VISIBLE);
                tvNoMeals.setVisibility(View.GONE);
            } else {
                // Show empty state
                layoutMealContent.setVisibility(View.GONE);
                tvNoMeals.setVisibility(View.VISIBLE);
            }
        });

        viewModel.getLastMealTime().observe(getViewLifecycleOwner(), time -> {
            if (time != null) {
                tvMealTime.setText(time);
                tvMealTime.setVisibility(View.VISIBLE);
            } else {
                tvMealTime.setVisibility(View.GONE);
            }
        });

        viewModel.getLastMealNote().observe(getViewLifecycleOwner(), note -> {
            if (note != null && !note.isEmpty()) {
                tvMealNote.setText(note);
                tvMealNote.setVisibility(View.VISIBLE);
            } else {
                tvMealNote.setVisibility(View.GONE);
            }
        });

        viewModel.getRecommendedFoods().observe(getViewLifecycleOwner(), foods -> {
            if (foods != null) {
                // Limit to 3 items
                int limit = Math.min(foods.size(), 3);
                foodAdapter.submitList(foods.subList(0, limit));
            }
        });
        
        viewModel.getWaterCount().observe(getViewLifecycleOwner(), count -> {
            updateWaterUI();
        });
        
        viewModel.getWaterTarget().observe(getViewLifecycleOwner(), target -> {
            updateWaterUI();
        });
    }

    private void updateWaterUI() {
        Integer count = viewModel.getWaterCount().getValue();
        Integer target = viewModel.getWaterTarget().getValue();
        
        if (count != null && target != null) {
            tvWaterCount.setText(count + "/" + target + " verres");
            pbWater.setMax(target);
            pbWater.setProgress(count);
        }
    }
}
