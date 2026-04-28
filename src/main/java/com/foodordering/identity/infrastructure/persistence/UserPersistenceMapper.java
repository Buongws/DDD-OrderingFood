package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.UserAccount;
import org.springframework.stereotype.Component;

@Component
public class UserPersistenceMapper {

    UserEntity toEntity(UserAccount user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.id());
        entity.setEmail(user.email());
        entity.setPasswordHash(user.passwordHash());
        entity.setFullName(user.fullName());
        entity.setRole(user.role());
        entity.setCreatedAt(user.createdAt());
        return entity;
    }

    UserAccount toDomain(UserEntity entity) {
        return new UserAccount(
                entity.getId(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getFullName(),
                entity.getRole(),
                entity.getCreatedAt()
        );
    }
}
