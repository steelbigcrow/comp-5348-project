package com.comp5348.practice9.group5.store.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(
                "0123456789012345678901234567890101234567890123456789012345678901",
                900,
                604800
        );
    }

    @Test
    void shouldGenerateAndParseAccessToken() {
        String token = jwtService.generateAccessToken(7L, "user@example.com");

        AuthenticatedUserPrincipal principal = jwtService.parseAccessToken(token);

        assertEquals(7L, principal.userId());
        assertEquals("user@example.com", principal.email());
    }

    @Test
    void shouldGenerateAndParseRefreshToken() {
        String token = jwtService.generateRefreshToken(7L);

        RefreshTokenPrincipal principal = jwtService.parseRefreshToken(token);

        assertEquals(7L, principal.userId());
        assertNotNull(principal.tokenId());
        assertNotNull(principal.expiresAt());
    }

    @Test
    void shouldRejectUsingRefreshTokenAsAccessToken() {
        String refreshToken = jwtService.generateRefreshToken(7L);

        assertThrows(RuntimeException.class, () -> jwtService.parseAccessToken(refreshToken));
    }
}
