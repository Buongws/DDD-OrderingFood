package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.RefreshToken;
import com.foodordering.identity.domain.RefreshTokenRepository;
import java.time.Instant;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaRefreshTokenRepository implements RefreshTokenRepository {

    private final SpringDataRefreshTokenRepository springDataRefreshTokenRepository;
    private final RefreshTokenPersistenceMapper mapper;

    public JpaRefreshTokenRepository(
            SpringDataRefreshTokenRepository springDataRefreshTokenRepository,
            RefreshTokenPersistenceMapper mapper
    ) {
        this.springDataRefreshTokenRepository = springDataRefreshTokenRepository;
        this.mapper = mapper;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return mapper.toDomain(springDataRefreshTokenRepository.save(mapper.toEntity(refreshToken)));
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return springDataRefreshTokenRepository.findByTokenHash(tokenHash)
                .map(mapper::toDomain);
    }

    @Override
    public void revokeActiveTokensForUser(Long userId, Instant revokedAt) {
        springDataRefreshTokenRepository.revokeActiveTokensForUser(userId, revokedAt);
    }
}
