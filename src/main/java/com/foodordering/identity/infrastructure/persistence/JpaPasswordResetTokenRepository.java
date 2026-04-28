package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.PasswordResetToken;
import com.foodordering.identity.domain.PasswordResetTokenRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaPasswordResetTokenRepository implements PasswordResetTokenRepository {

    private final SpringDataPasswordResetTokenRepository springDataPasswordResetTokenRepository;
    private final PasswordResetTokenPersistenceMapper mapper;

    public JpaPasswordResetTokenRepository(
            SpringDataPasswordResetTokenRepository springDataPasswordResetTokenRepository,
            PasswordResetTokenPersistenceMapper mapper
    ) {
        this.springDataPasswordResetTokenRepository = springDataPasswordResetTokenRepository;
        this.mapper = mapper;
    }

    @Override
    public PasswordResetToken save(PasswordResetToken passwordResetToken) {
        return mapper.toDomain(springDataPasswordResetTokenRepository.save(mapper.toEntity(passwordResetToken)));
    }

    @Override
    public Optional<PasswordResetToken> findByTokenHash(String tokenHash) {
        return springDataPasswordResetTokenRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }

    @Override
    public void markActiveTokensUsedForUser(Long userId, Instant usedAt) {
        springDataPasswordResetTokenRepository.markActiveTokensUsedForUser(userId, usedAt);
    }
}
