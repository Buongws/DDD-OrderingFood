package com.foodordering.cart.infrastructure.persistence;

import com.foodordering.cart.domain.Cart;
import com.foodordering.cart.domain.CartRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCartRepository implements CartRepository {

    private final SpringDataCartRepository springDataRepository;
    private final CartPersistenceMapper mapper;

    public JpaCartRepository(SpringDataCartRepository springDataRepository, CartPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<Cart> findByUserId(Long userId) {
        return springDataRepository.findByUserId(userId)
                .map(mapper::toDomain);
    }

    @Override
    public Cart save(Cart cart) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(cart)));
    }
}
