package com.comp5348.practice9.group5.store.service;

import com.comp5348.practice9.group5.store.dto.AuthTokens;
import com.comp5348.practice9.group5.store.model.User;
import com.comp5348.practice9.group5.store.repository.UserRepository;
import com.comp5348.practice9.group5.store.security.JwtService;
import com.comp5348.practice9.group5.store.security.RefreshTokenPrincipal;
import com.comp5348.practice9.group5.store.util.ServiceResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerShouldPersistEncodedPasswordAndRefreshSession() {
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            if (user.getId() == 0L) {
                user.setId(1L);
            }
            return user;
        });
        when(jwtService.generateAccessToken(1L, "user@example.com")).thenReturn("access-1");
        when(jwtService.generateRefreshToken(1L)).thenReturn("refresh-1");
        lenient().when(jwtService.calculateRefreshTokenExpiry()).thenReturn(Instant.now().plusSeconds(600));

        ServiceResult<AuthTokens> result = authService.register(
                "Test",
                "User",
                "user@example.com",
                "password123"
        );

        assertTrue(result.isSuccess());
        assertEquals("access-1", result.getData().accessToken());
        assertEquals("refresh-1", result.getData().refreshToken());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, atLeastOnce()).save(captor.capture());
        User savedUser = captor.getAllValues().get(captor.getAllValues().size() - 1);
        assertEquals("encoded-password", savedUser.getPasswordHash());
        assertNotNull(savedUser.getRefreshTokenHash());
        assertNotEquals("refresh-1", savedUser.getRefreshTokenHash());
        assertNotNull(savedUser.getRefreshTokenExpiry());
    }

    @Test
    void refreshShouldRotateTokensWhenStoredSessionMatches() {
        User user = new User("Test", "User", "user@example.com", "encoded-password");
        user.setId(1L);
        user.setRefreshTokenHash(AuthService.hashToken("refresh-old"));
        user.setRefreshTokenExpiry(Instant.now().plusSeconds(600));

        when(jwtService.parseRefreshToken("refresh-old"))
                .thenReturn(new RefreshTokenPrincipal(1L, "refresh-jti", Instant.now().plusSeconds(600)));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateAccessToken(1L, "user@example.com")).thenReturn("access-new");
        when(jwtService.generateRefreshToken(1L)).thenReturn("refresh-new");
        lenient().when(jwtService.calculateRefreshTokenExpiry()).thenReturn(Instant.now().plusSeconds(600));

        ServiceResult<AuthTokens> result = authService.refresh("refresh-old");

        assertTrue(result.isSuccess());
        assertEquals("access-new", result.getData().accessToken());
        assertEquals("refresh-new", result.getData().refreshToken());
        assertEquals(AuthService.hashToken("refresh-new"), user.getRefreshTokenHash());
    }
}
