package com.comp5348.practice9.group5.store.dto;

public class AuthResponse {
    private final String accessToken;
    private final UserDTO user;

    public AuthResponse(String accessToken, UserDTO user) {
        this.accessToken = accessToken;
        this.user = user;
    }

    public static AuthResponse from(AuthTokens tokens) {
        return new AuthResponse(tokens.accessToken(), tokens.user());
    }

    public String getAccessToken() {
        return accessToken;
    }

    public UserDTO getUser() {
        return user;
    }
}
