package com.comp5348.practice9.group5.store.security;

import com.comp5348.practice9.group5.store.model.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final long accessTokenExpirationSeconds;
    private final long refreshTokenExpirationSeconds;

    public JwtService(
            @Value("${auth.jwt.secret:0123456789012345678901234567890123456789012345678901234567890123}") String secret,
            @Value("${auth.jwt.access-token-expiration-seconds:900}") long accessTokenExpirationSeconds,
            @Value("${auth.jwt.refresh-token-expiration-seconds:604800}") long refreshTokenExpirationSeconds
    ) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationSeconds = accessTokenExpirationSeconds;
        this.refreshTokenExpirationSeconds = refreshTokenExpirationSeconds;
    }

    public String generateAccessToken(User user) {
        return generateAccessToken(user.getId(), user.getEmail());
    }

    public String generateAccessToken(long userId, String email) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("email", email)
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTokenExpirationSeconds)))
                .signWith(signingKey)
                .compact();
    }

    public String generateRefreshToken(User user) {
        return generateRefreshToken(user.getId());
    }

    public String generateRefreshToken(long userId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim("type", "refresh")
                .claim("jti", UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(refreshTokenExpirationSeconds)))
                .signWith(signingKey)
                .compact();
    }

    public AuthenticatedUserPrincipal parseAccessToken(String token) {
        Claims claims = parseClaims(token);
        String tokenType = claims.get("type", String.class);
        if (!"access".equals(tokenType)) {
            throw new IllegalArgumentException("Token type must be access");
        }
        return new AuthenticatedUserPrincipal(Long.parseLong(claims.getSubject()), claims.get("email", String.class));
    }

    public RefreshTokenPrincipal parseRefreshToken(String token) {
        Claims claims = parseClaims(token);
        String tokenType = claims.get("type", String.class);
        if (!"refresh".equals(tokenType)) {
            throw new IllegalArgumentException("Token type must be refresh");
        }
        return new RefreshTokenPrincipal(
                Long.parseLong(claims.getSubject()),
                claims.get("jti", String.class),
                claims.getExpiration().toInstant()
        );
    }

    public String extractTokenType(String token) {
        return parseClaims(token).get("type", String.class);
    }

    public Instant refreshTokenExpiryFromNow() {
        return Instant.now().plusSeconds(refreshTokenExpirationSeconds);
    }

    public Instant calculateRefreshTokenExpiry() {
        return refreshTokenExpiryFromNow();
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
