package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class RegisterRequest {
    @SerializedName("name")
    private String name;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("password")
    private String password;
    
    @SerializedName("phone")
    private String phone;

    @SerializedName("allergies")
    private List<String> allergies;

    @SerializedName("preferences")
    private List<String> preferences;

    @SerializedName("pregnancy_month")
    private int pregnancyMonth;

    public RegisterRequest(String name, String email, String password, String phone, List<String> allergies, List<String> preferences, int pregnancyMonth) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.allergies = allergies;
        this.preferences = preferences;
        this.pregnancyMonth = pregnancyMonth;
    }
}
