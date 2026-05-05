package com.foodordering.identity.domain;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository {

    PasswordResetToken save(PasswordResetToken passwordResetToken);

    Optional<PasswordResetToken> findByTokenHash(String tokenHash);

    void markActiveTokensUsedForUser(Long userId, Instant usedAt);
}
