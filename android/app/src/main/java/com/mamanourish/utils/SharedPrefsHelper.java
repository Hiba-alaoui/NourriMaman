package com.mamanourish.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.mamanourish.data.model.User;

public class SharedPrefsHelper {
    private static final String PREF_NAME = "mamanourish_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER = "user_data";

    private static final String KEY_ONBOARDING_COMPLETE = "onboarding_complete";
    
    // Hydration keys
    private static final String KEY_WATER_COUNT = "water_count";
    private static final String KEY_WATER_TARGET = "water_target";
    private static final String KEY_WATER_DATE = "water_date";

    private SharedPreferences prefs;
    private Gson gson;

    public SharedPrefsHelper(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveToken(String token) {
        prefs.edit().putString(KEY_TOKEN, token).apply();
    }

    public String getToken() {
        return prefs.getString(KEY_TOKEN, null);
    }

    public void saveUser(User user) {
        String json = gson.toJson(user);
        prefs.edit().putString(KEY_USER, json).apply();
    }

    public User getUser() {
        String json = prefs.getString(KEY_USER, null);
        if (json == null) return null;
        return gson.fromJson(json, User.class);
    }

    public void clearAuth() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER)
            .apply();
    }
    
    // Kept for backward compatibility if needed, but discouraged for logout
    public void clearAll() {
        prefs.edit().clear().apply();
    }
    


    public boolean isLoggedIn() {
        return getToken() != null;
    }

    public void setOnboardingComplete(boolean complete) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, complete).apply();
    }

    public boolean isOnboardingComplete() {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false);
    }

    // Active days tracking (user-specific) - counts unique days, not logins
    public void trackActiveDay(int userId) {
        String dateKey = "last_active_date_" + userId;
        String countKey = "active_days_" + userId;
        
        // Get current date (format: yyyy-MM-dd)
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        String today = dateFormat.format(new java.util.Date());
        String lastDate = prefs.getString(dateKey, "");
        
        // Only increment if it's a new day
        if (!today.equals(lastDate)) {
            int count = prefs.getInt(countKey, 0);
            prefs.edit()
                .putInt(countKey, count + 1)
                .putString(dateKey, today)
                .apply();
        }
    }

    public int getActiveDays(int userId) {
        String countKey = "active_days_" + userId;
        return prefs.getInt(countKey, 0);
    }

    // Hydration Management (User Specific)
    public int getWaterCount(int userId) {
        checkDailyWaterReset(userId);
        String key = KEY_WATER_COUNT + "_" + userId;
        return prefs.getInt(key, 0);
    }

    public void setWaterCount(int userId, int count) {
        checkDailyWaterReset(userId);
        String key = KEY_WATER_COUNT + "_" + userId;
        prefs.edit().putInt(key, count).apply();
    }

    public int getWaterTarget(int userId) {
        String key = KEY_WATER_TARGET + "_" + userId;
        return prefs.getInt(key, 8); // Default 8 glasses
    }

    public void setWaterTarget(int userId, int target) {
        String key = KEY_WATER_TARGET + "_" + userId;
        prefs.edit().putInt(key, target).apply();
    }

    private void checkDailyWaterReset(int userId) {
        java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US);
        String today = dateFormat.format(new java.util.Date());
        
        String keyDate = KEY_WATER_DATE + "_" + userId;
        String keyCount = KEY_WATER_COUNT + "_" + userId;
        
        String lastDate = prefs.getString(keyDate, "");

        if (!today.equals(lastDate)) {
            // New day, reset counter for this user
            prefs.edit()
                .putInt(keyCount, 0)
                .putString(keyDate, today)
                .apply();
        }
    }


}
