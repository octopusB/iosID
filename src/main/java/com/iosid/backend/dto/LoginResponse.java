package com.iosid.backend.dto;

public class LoginResponse {

    private String token;
    private UserResponse user;
    private AccessResponse access;

    public LoginResponse(String token, UserResponse user, AccessResponse access) {
        this.token = token;
        this.user = user;
        this.access = access;
    }

    public String getToken() {
        return token;
    }

    public UserResponse getUser() {
        return user;
    }

    public AccessResponse getAccess() {
        return access;
    }
}
