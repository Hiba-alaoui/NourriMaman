package com.mamanourish.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.NumberPicker;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.mamanourish.R;
import com.mamanourish.data.network.ApiService;
import com.mamanourish.data.network.RetrofitClient;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.android.material.slider.Slider;
import android.widget.TextView;

public class OnboardingPreferencesFragment extends Fragment {

    private ChipGroup chipGroupPreferences;
    private Slider sliderPregnancyMonth;
    private TextView tvPregnancyMonthValue;
    private List<String> selectedPreferences = new ArrayList<>();
    private List<String> allergies = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_preferences, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        chipGroupPreferences = view.findViewById(R.id.chipGroupPreferences);
        sliderPregnancyMonth = view.findViewById(R.id.sliderPregnancyMonth);
        tvPregnancyMonthValue = view.findViewById(R.id.tvPregnancyMonthValue);
        MaterialButton btnFinish = view.findViewById(R.id.btnFinish);
        View tvSkip = view.findViewById(R.id.tvSkip);

        // Get allergies from previous screen
        if (getArguments() != null) {
            allergies = getArguments().getStringArrayList("allergies");
            if (allergies == null) allergies = new ArrayList<>();
        }

        setupSlider();
        setupChipListeners();

        btnFinish.setOnClickListener(v -> finishOnboarding());
        tvSkip.setOnClickListener(v -> skipOnboarding());
    }

    private void setupSlider() {
        sliderPregnancyMonth.addOnChangeListener((slider, value, fromUser) -> {
            int month = (int) value;
            tvPregnancyMonthValue.setText(month + (month == 1 ? "er mois" : "ème mois"));
        });
    }

    private void setupChipListeners() {
        for (int i = 0; i < chipGroupPreferences.getChildCount(); i++) {
            View child = chipGroupPreferences.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    String preferenceText = chip.getText().toString();
                    if (isChecked) {
                        selectedPreferences.add(preferenceText);
                    } else {
                        selectedPreferences.remove(preferenceText);
                    }
                });
            }
        }
    }

    private void finishOnboarding() {
        int pregnancyMonth = (int) sliderPregnancyMonth.getValue();
        updateUserProfile(allergies, selectedPreferences, pregnancyMonth);
    }

    private void updateUserProfile(List<String> allergies, List<String> preferences, int pregnancyMonth) {
        // Mark onboarding as complete
        SharedPrefsHelper prefsHelper = new SharedPrefsHelper(requireContext());
        prefsHelper.setOnboardingComplete(true);

        // Navigate to LoginFragment with data
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("allergies", new ArrayList<>(allergies));
        bundle.putStringArrayList("preferences", new ArrayList<>(preferences));
        bundle.putInt("pregnancy_month", pregnancyMonth);

        com.mamanourish.ui.auth.RegisterFragment registerFragment = new com.mamanourish.ui.auth.RegisterFragment();
        registerFragment.setArguments(bundle);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(registerFragment);
        }
    }

    private void skipOnboarding() {
        // Mark onboarding as complete
        SharedPrefsHelper prefsHelper = new SharedPrefsHelper(requireContext());
        prefsHelper.setOnboardingComplete(true);

        // Navigate to LoginFragment without data
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(new com.mamanourish.ui.auth.RegisterFragment());
        }
    }
}
