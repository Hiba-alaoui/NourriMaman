package com.mamanourish.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.mamanourish.R;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

public class LoginFragment extends Fragment {

    private AuthViewModel viewModel;
    private SharedPrefsHelper prefsHelper;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private TextView tvRegisterLink;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        prefsHelper = new SharedPrefsHelper(requireContext());

        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        progressBar = view.findViewById(R.id.progressBar);
        tvRegisterLink = view.findViewById(R.id.tvRegisterLink);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString();
            String password = etPassword.getText().toString();
            if (!email.isEmpty() && !password.isEmpty()) {
                viewModel.login(email, password);
            } else {
                Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        tvRegisterLink.setOnClickListener(v -> {
            // Navigate to Onboarding Start
            com.mamanourish.ui.onboarding.OnboardingWelcomeFragment welcomeFragment = new com.mamanourish.ui.onboarding.OnboardingWelcomeFragment();
            ((MainActivity) requireActivity()).loadFragment(welcomeFragment);
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnLogin.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
        });

        viewModel.getAuthResult().observe(getViewLifecycleOwner(), authResponse -> {
            prefsHelper.saveToken(authResponse.getAccessToken());
            prefsHelper.saveUser(authResponse.getUser());
            
            // Track active day for this user (only increments once per day)
            int userId = authResponse.getUser().getId();
            prefsHelper.trackActiveDay(userId);
            
            Toast.makeText(getContext(), "Login Successful", Toast.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).onLoginSuccess();
        });
    }
}
