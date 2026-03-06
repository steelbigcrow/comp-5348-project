package com.comp5348.practice9.group5.store.security;

import java.time.Instant;

public record RefreshTokenPrincipal(long userId, String tokenId, Instant expiresAt) {
}
