package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.PasswordResetToken;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

@Component
public class PasswordResetTokenPersistenceMapper {

    private final EntityManager entityManager;

    public PasswordResetTokenPersistenceMapper(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    PasswordResetTokenEntity toEntity(PasswordResetToken token) {
        PasswordResetTokenEntity entity = new PasswordResetTokenEntity();
        entity.setId(token.id());
        entity.setUser(entityManager.getReference(UserEntity.class, token.userId()));
        entity.setTokenHash(token.tokenHash());
        entity.setExpiresAt(token.expiresAt());
        entity.setUsedAt(token.usedAt());
        entity.setCreatedAt(token.createdAt());
        return entity;
    }

    PasswordResetToken toDomain(PasswordResetTokenEntity entity) {
        return new PasswordResetToken(
                entity.getId(),
                entity.getUser().getId(),
                entity.getTokenHash(),
                entity.getExpiresAt(),
                entity.getUsedAt(),
                entity.getCreatedAt()
        );
    }
}
