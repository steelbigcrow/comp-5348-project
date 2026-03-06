package com.comp5348.practice9.group5.store.dto;

public record AuthTokens(String accessToken, String refreshToken, UserDTO user) {
    public AuthTokens(UserDTO user, String accessToken, String refreshToken) {
        this(accessToken, refreshToken, user);
    }
}
