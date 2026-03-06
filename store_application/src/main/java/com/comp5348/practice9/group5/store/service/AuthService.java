package com.comp5348.practice9.group5.store.service;

import com.comp5348.practice9.group5.store.dto.AuthTokens;
import com.comp5348.practice9.group5.store.dto.UserDTO;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.repository.UserRepository;
import com.comp5348.practice9.group5.store.security.JwtService;
import com.comp5348.practice9.group5.store.security.RefreshTokenPrincipal;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public ServiceResult<AuthTokens> register(String firstName, String lastName, String email, String password) {
        if (userRepository.existsByEmail(email)) {
            return ServiceResult.failure("Email already exists");
        }

        User user = new User(firstName, lastName, email, passwordEncoder.encode(password));
        userRepository.save(user);
        return ServiceResult.success(issueTokens(user));
    }

    @Transactional
    public ServiceResult<AuthTokens> login(String email, String password) {
        Optional<User> optionalUser = userRepository.findByEmail(email);
        if (optionalUser.isEmpty()) {
            return ServiceResult.failure("User not found");
        }

        User user = optionalUser.get();
        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            return ServiceResult.failure("Incorrect password");
        }

        return ServiceResult.success(issueTokens(user));
    }

    @Transactional
    public ServiceResult<AuthTokens> refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return ServiceResult.failure("Refresh token is missing");
        }

        try {
            RefreshTokenPrincipal principal = jwtService.parseRefreshToken(refreshToken);
            Optional<User> optionalUser = userRepository.findById(principal.userId());
            if (optionalUser.isEmpty()) {
                return ServiceResult.failure("User not found");
            }

            User user = optionalUser.get();
            if (user.getRefreshTokenHash() == null || user.getRefreshTokenExpiry() == null) {
                return ServiceResult.failure("Refresh token is invalid");
            }
            if (user.getRefreshTokenExpiry().isBefore(Instant.now())) {
                return ServiceResult.failure("Refresh token is expired");
            }
            if (!hashToken(refreshToken).equals(user.getRefreshTokenHash())) {
                return ServiceResult.failure("Refresh token is invalid");
            }

            return ServiceResult.success(issueTokens(user));
        } catch (RuntimeException exception) {
            return ServiceResult.failure("Refresh token is invalid");
        }
    }

    @Transactional
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }

        try {
            RefreshTokenPrincipal principal = jwtService.parseRefreshToken(refreshToken);
            userRepository.findById(principal.userId()).ifPresent(this::clearRefreshToken);
        } catch (RuntimeException ignored) {
        }
    }

    private AuthTokens issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = jwtService.generateRefreshToken(user.getId());
        user.setRefreshTokenHash(hashToken(refreshToken));
        user.setRefreshTokenExpiry(jwtService.calculateRefreshTokenExpiry());
        userRepository.save(user);
        return new AuthTokens(accessToken, refreshToken, new UserDTO(user));
    }

    private void clearRefreshToken(User user) {
        user.setRefreshTokenHash(null);
        user.setRefreshTokenExpiry((Instant) null);
        userRepository.save(user);
    }

    public static String hashToken(String refreshToken) {
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            byte[] digest = messageDigest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("Unable to hash refresh token", exception);
        }
    }
}

