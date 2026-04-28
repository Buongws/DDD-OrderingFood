package com.foodordering.identity.infrastructure.persistence;

import com.foodordering.identity.domain.UserAccount;
import com.foodordering.identity.domain.UserRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaUserRepository implements UserRepository {

    private final SpringDataUserRepository springDataUserRepository;
    private final UserPersistenceMapper mapper;

    public JpaUserRepository(SpringDataUserRepository springDataUserRepository, UserPersistenceMapper mapper) {
        this.springDataUserRepository = springDataUserRepository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByEmail(String email) {
        return springDataUserRepository.existsByEmail(email.trim().toLowerCase());
    }

    @Override
    public Optional<UserAccount> findByEmail(String email) {
        return springDataUserRepository.findByEmail(email.trim().toLowerCase())
                .map(mapper::toDomain);
    }

    @Override
    public UserAccount save(UserAccount user) {
        return mapper.toDomain(springDataUserRepository.save(mapper.toEntity(user)));
    }
}
