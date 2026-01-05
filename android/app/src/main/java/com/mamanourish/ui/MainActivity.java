package com.mamanourish.ui;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.mamanourish.R;
import com.mamanourish.ui.auth.LoginFragment;
import com.mamanourish.ui.food.FoodListFragment;
import com.mamanourish.ui.home.HomeFragment;
import com.mamanourish.ui.onboarding.OnboardingWelcomeFragment;
import com.mamanourish.ui.profile.ProfileFragment;
import com.mamanourish.utils.SharedPrefsHelper;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private SharedPrefsHelper prefsHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefsHelper = new SharedPrefsHelper(this);
        bottomNav = findViewById(R.id.bottom_navigation);

        if (!prefsHelper.isOnboardingComplete()) {
            bottomNav.setVisibility(View.GONE);
            loadFragment(new OnboardingWelcomeFragment());
        } else if (!prefsHelper.isLoggedIn()) {
            bottomNav.setVisibility(View.GONE);
            loadFragment(new LoginFragment());
        } else {
            loadFragment(new HomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int itemId = item.getItemId();
            
            if (itemId == R.id.nav_home) {
                fragment = new HomeFragment();
            } else if (itemId == R.id.nav_foods) {
                fragment = new FoodListFragment();
            } else if (itemId == R.id.nav_journal) {
                fragment = new com.mamanourish.ui.journal.JournalFragment();
            } else if (itemId == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    public void loadFragment(Fragment fragment) {
        loadFragment(fragment, false);
    }

    public void loadFragment(Fragment fragment, boolean addToBackStack) {
        FragmentManager fm = getSupportFragmentManager();
        androidx.fragment.app.FragmentTransaction transaction = fm.beginTransaction()
                .replace(R.id.nav_host_fragment, fragment);
        
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        
        transaction.commit();
    }
    
    public void onLoginSuccess() {
        bottomNav.setVisibility(View.VISIBLE);
        loadFragment(new HomeFragment());
    }
    
    public void onLogout() {
        prefsHelper.clearAuth();
        bottomNav.setVisibility(View.GONE);
        loadFragment(new LoginFragment());
    }

    public void onOnboardingComplete() {
        if (!prefsHelper.isLoggedIn()) {
            bottomNav.setVisibility(View.GONE);
            loadFragment(new LoginFragment());
        } else {
            bottomNav.setVisibility(View.VISIBLE);
            loadFragment(new HomeFragment());
        }
    }
}
