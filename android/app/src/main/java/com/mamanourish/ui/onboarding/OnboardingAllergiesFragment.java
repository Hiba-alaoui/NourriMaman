package com.mamanourish.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.mamanourish.R;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

public class OnboardingAllergiesFragment extends Fragment {

    private ChipGroup chipGroupAllergies;
    private List<String> selectedAllergies = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_allergies, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        chipGroupAllergies = view.findViewById(R.id.chipGroupAllergies);
        MaterialButton btnNext = view.findViewById(R.id.btnNext);
        View tvSkip = view.findViewById(R.id.tvSkip);

        setupChipListeners();

        btnNext.setOnClickListener(v -> navigateToNext());
        tvSkip.setOnClickListener(v -> skipOnboarding());
    }

    private void setupChipListeners() {
        for (int i = 0; i < chipGroupAllergies.getChildCount(); i++) {
            View child = chipGroupAllergies.getChildAt(i);
            if (child instanceof Chip) {
                Chip chip = (Chip) child;
                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    String allergyText = chip.getText().toString();
                    if (isChecked) {
                        selectedAllergies.add(allergyText);
                    } else {
                        selectedAllergies.remove(allergyText);
                    }
                });
            }
        }
    }

    private void navigateToNext() {
        // Save allergies to bundle
        Bundle bundle = new Bundle();
        bundle.putStringArrayList("allergies", new ArrayList<>(selectedAllergies));

        OnboardingPreferencesFragment fragment = new OnboardingPreferencesFragment();
        fragment.setArguments(bundle);

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(fragment);
        }
    }

    private void skipOnboarding() {
        SharedPrefsHelper prefsHelper = new SharedPrefsHelper(requireContext());
        prefsHelper.setOnboardingComplete(true);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onOnboardingComplete();
        }
    }
}
