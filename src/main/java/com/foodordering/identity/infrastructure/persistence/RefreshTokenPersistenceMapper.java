package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.RefreshToken;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenPersistenceMapper {

    private final EntityManager entityManager;

    public RefreshTokenPersistenceMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    RefreshTokenEntity toEntity(RefreshToken token) {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setId(token.id());
        entity.setUser(entityManager.getReference(UserEntity.class, token.userId()));
        entity.setTokenHash(token.tokenHash());
        entity.setExpiresAt(token.expiresAt());
        entity.setRevokedAt(token.revokedAt());
        entity.setCreatedAt(token.createdAt());
        return entity;
    }

    RefreshToken toDomain(RefreshTokenEntity entity) {
        return new RefreshToken(
                entity.getId(),
                entity.getUser().getId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getRevokedAt(),
                entity.getCreatedAt()
        );
    }
}
