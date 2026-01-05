package com.mamanourish.ui.onboarding;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.mamanourish.R;
import com.mamanourish.ui.MainActivity;
import com.mamanourish.utils.SharedPrefsHelper;

import java.util.ArrayList;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private Button btnNext;
    private TextView tvSkip;
    private OnboardingAdapter adapter;
    private SharedPrefsHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        prefsHelper = new SharedPrefsHelper(this);
        if (prefsHelper.isLoggedIn()) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_onboarding);

        viewPager = findViewById(R.id.viewPager);
        btnNext = findViewById(R.id.btnNext);
        tvSkip = findViewById(R.id.tvSkip);

        List<OnboardingItem> items = new ArrayList<>();
        items.add(new OnboardingItem("Bienvenue sur MamaNourish", "L'application dédiée à votre nutrition pendant l'allaitement."));
        items.add(new OnboardingItem("Aliments Recommandés", "Découvrez les meilleurs aliments pour vous et votre bébé."));
        items.add(new OnboardingItem("Suivi des Repas", "Gardez un historique de vos repas pour une alimentation équilibrée."));

        adapter = new OnboardingAdapter(items);
        viewPager.setAdapter(adapter);

        btnNext.setOnClickListener(v -> {
            if (viewPager.getCurrentItem() < items.size() - 1) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                finishOnboarding();
            }
        });

        tvSkip.setOnClickListener(v -> finishOnboarding());
    }

    private void finishOnboarding() {
        // Navigate to Login/Register in MainActivity (which handles auth state)
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
