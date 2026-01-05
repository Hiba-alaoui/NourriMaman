package com.mamanourish.ui.onboarding;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.mamanourish.R;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

public class OnboardingWelcomeFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MaterialButton btnNext = view.findViewById(R.id.btnNext);
        View tvSkip = view.findViewById(R.id.tvSkip);

        btnNext.setOnClickListener(v -> navigateToNext());
        tvSkip.setOnClickListener(v -> skipOnboarding());
    }

    private void navigateToNext() {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).loadFragment(new OnboardingAllergiesFragment());
        }
    }

    private void skipOnboarding() {
        // Skip to main app
        SharedPrefsHelper prefsHelper = new SharedPrefsHelper(requireContext());
        prefsHelper.setOnboardingComplete(true);
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).onOnboardingComplete();
        }
    }
}
