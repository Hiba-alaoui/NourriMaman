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

public class RegisterFragment extends Fragment {

    private AuthViewModel viewModel;
    private SharedPrefsHelper prefsHelper;
    private EditText etName, etEmail, etPhone, etPassword;
    private Button btnRegister;
    private ProgressBar progressBar;
    private TextView tvLoginLink;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        prefsHelper = new SharedPrefsHelper(requireContext());

        etName = view.findViewById(R.id.etName);
        etEmail = view.findViewById(R.id.etEmail);
        etPhone = view.findViewById(R.id.etPhone);
        etPassword = view.findViewById(R.id.etPassword);
        btnRegister = view.findViewById(R.id.btnRegister);
        progressBar = view.findViewById(R.id.progressBar);
        tvLoginLink = view.findViewById(R.id.tvLoginLink);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString();
            
            // Validation
            if (name.isEmpty()) {
                etName.setError("Le nom est requis");
                etName.requestFocus();
                return;
            }
            
            if (email.isEmpty()) {
                etEmail.setError("L'email est requis");
                etEmail.requestFocus();
                return;
            }
            
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Format d'email invalide");
                etEmail.requestFocus();
                return;
            }
            
            if (password.isEmpty()) {
                etPassword.setError("Le mot de passe est requis");
                etPassword.requestFocus();
                return;
            }
            
            if (password.length() < 8) {
                etPassword.setError("Le mot de passe doit contenir au moins 8 caractères");
                etPassword.requestFocus();
                return;
            }
            
            // All validations passed
            java.util.List<String> allergies = new java.util.ArrayList<>();
            java.util.List<String> preferences = new java.util.ArrayList<>();
            int pregnancyMonth = 0;

            if (getArguments() != null) {
                allergies = getArguments().getStringArrayList("allergies");
                preferences = getArguments().getStringArrayList("preferences");
                pregnancyMonth = getArguments().getInt("pregnancy_month", 0);
            }
            
            viewModel.register(name, email, password, phone, allergies, preferences, pregnancyMonth);
        });

        tvLoginLink.setOnClickListener(v -> {
            ((MainActivity) requireActivity()).loadFragment(new LoginFragment());
        });

        observeViewModel();
    }

    private void observeViewModel() {
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnRegister.setEnabled(!isLoading);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
        });

        viewModel.getAuthResult().observe(getViewLifecycleOwner(), authResponse -> {
            prefsHelper.saveToken(authResponse.getAccessToken());
            prefsHelper.saveUser(authResponse.getUser());
            
            // Track active day for this user (first day)
            int userId = authResponse.getUser().getId();
            prefsHelper.trackActiveDay(userId);
            
            Toast.makeText(getContext(), "Registration Successful", Toast.LENGTH_SHORT).show();
            ((MainActivity) requireActivity()).onLoginSuccess();
        });
    }
}
