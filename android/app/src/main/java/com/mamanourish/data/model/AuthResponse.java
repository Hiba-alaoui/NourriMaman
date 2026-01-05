package com.mamanourish.data.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("access_token")
    private String accessToken;
    
    @SerializedName("user")
    private User user;
    
    @SerializedName("message")
    private String message;

    public String getAccessToken() { return accessToken; }
    public User getUser() { return user; }
    public String getMessage() { return message; }
}
