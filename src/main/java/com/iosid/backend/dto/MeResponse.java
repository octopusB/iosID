package com.iosid.backend.dto;

public class MeResponse {

    private UserResponse user;
    private AccessResponse access;

    public MeResponse(UserResponse user, AccessResponse access) {
        this.user = user;
        this.access = access;
    }

    public UserResponse getUser() {
        return user;
    }

    public AccessResponse getAccess() {
        return access;
    }
}
