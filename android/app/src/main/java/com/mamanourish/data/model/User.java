package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private int id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("phone")
    private String phone;

    @SerializedName("pregnancy_month")
    private Integer pregnancyMonth;

    public User() {}

    public User(String name, String email, String phone, Integer pregnancyMonth) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.pregnancyMonth = pregnancyMonth;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public Integer getPregnancyMonth() { return pregnancyMonth; }
}
