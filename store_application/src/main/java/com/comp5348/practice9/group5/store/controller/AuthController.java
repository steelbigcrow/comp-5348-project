package com.comp5348.practice9.group5.store.controller;

import com.comp5348.practice9.group5.store.dto.AuthResponse;
import com.comp5348.practice9.group5.store.dto.AuthTokens;
import com.comp5348.practice9.group5.store.service.AuthService;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import com.comp5348.practice9.group5.store.util.ValidationUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@CrossOrigin(origins = "${app.cors.allowed-origin:https://localhost:3000}", allowCredentials = "true")
@RequestMapping("/store/auth")
public class AuthController {
    private final AuthService authService;
    private final String refreshCookieName;
    private final long refreshTokenExpirationSeconds;
    private final boolean refreshCookieSecure;

    public AuthController(
            AuthService authService,
            @Value("${auth.jwt.refresh-token-expiration-seconds:604800}") long refreshTokenExpirationSeconds,
            @Value("${auth.jwt.refresh-cookie-secure:true}") boolean refreshCookieSecure
    ) {
        this(authService, "refreshToken", refreshTokenExpirationSeconds, refreshCookieSecure);
    }

    public AuthController(AuthService authService, String refreshCookieName, boolean refreshCookieSecure) {
        this(authService, refreshCookieName, 604800L, refreshCookieSecure);
    }

    private AuthController(AuthService authService, String refreshCookieName, long refreshTokenExpirationSeconds, boolean refreshCookieSecure) {
        this.authService = authService;
        this.refreshCookieName = refreshCookieName;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
        this.refreshCookieSecure = refreshCookieSecure;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.firstName == null || request.firstName.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "First name cannot be empty"));
        }
        if (request.lastName == null || request.lastName.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Last name cannot be empty"));
        }
        if (!ValidationUtils.isValidEmail(request.email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid email format"));
        }
        if (!ValidationUtils.isValidPassword(request.password)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<AuthTokens> result = authService.register(request.firstName, request.lastName, request.email, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", result.getErrorMessage()));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.getData().refreshToken()).toString())
                .body(AuthResponse.from(result.getData()));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (!ValidationUtils.isValidEmail(request.email)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid email format"));
        }
        if (request.password == null || request.password.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", "Invalid password format"));
        }

        ServiceResult<AuthTokens> result = authService.login(request.email, request.password);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", result.getErrorMessage()));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.getData().refreshToken()).toString())
                .body(AuthResponse.from(result.getData()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@CookieValue(value = "refreshToken", required = false) String refreshToken) {
        ServiceResult<AuthTokens> result = authService.refresh(refreshToken);
        if (!result.isSuccess()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", result.getErrorMessage()));
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.getData().refreshToken()).toString())
                .body(AuthResponse.from(result.getData()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(value = "refreshToken", required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, clearRefreshCookie().toString())
                .body(Map.of("message", "Logged out"));
    }

    private ResponseCookie buildRefreshCookie(String refreshToken) {
        return ResponseCookie.from(refreshCookieName, refreshToken)
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .path("/")
                .sameSite("None")
                .maxAge(refreshTokenExpirationSeconds)
                .build();
    }

    private ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(refreshCookieName, "")
                .httpOnly(true)
                .secure(refreshCookieSecure)
                .path("/")
                .sameSite("None")
                .maxAge(0)
                .build();
    }

    public static class RegisterRequest {
        public String firstName;
        public String lastName;
        public String email;
        public String password;
    }

    public static class LoginRequest {
        public String email;
        public String password;
    }
}
