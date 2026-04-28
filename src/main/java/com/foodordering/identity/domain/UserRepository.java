package com.foodordering.identity.domain;

import java.util.Optional;

public interface UserRepository {

    boolean existsByEmail(String email);

    Optional<UserAccount> findByEmail(String email);

    UserAccount save(UserAccount user);
}
