package com.foodordering.identity.domain;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository {

    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void revokeActiveTokensForUser(Long userId, Instant revokedAt);
}
