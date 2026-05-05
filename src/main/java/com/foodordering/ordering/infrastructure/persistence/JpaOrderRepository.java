package com.foodordering.ordering.infrastructure.persistence;

import com.foodordering.ordering.domain.Order;
import com.foodordering.ordering.domain.OrderRepository;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

@Repository
public class JpaOrderRepository implements OrderRepository {

    private final SpringDataOrderRepository springDataRepository;
    private final OrderPersistenceMapper mapper;

    public JpaOrderRepository(SpringDataOrderRepository springDataRepository, OrderPersistenceMapper mapper) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public Page<Order> findAll(Pageable pageable) {
        return springDataRepository.findAll(pageable).map(mapper::toDomain);
    }

    @Override
    public Page<Order> findAllByUserId(Long userId, Pageable pageable) {
        return springDataRepository.findAllByUserId(userId, pageable).map(mapper::toDomain);
    }

    @Override
    public Optional<Order> findById(Long id) {
        return springDataRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Optional<Order> findByIdAndUserId(Long id, Long userId) {
        return springDataRepository.findByIdAndUserId(id, userId).map(mapper::toDomain);
    }

    @Override
    public boolean existsCompletedOrderContainingProduct(Long userId, Long productId) {
        return springDataRepository.existsCompletedOrderContainingProduct(userId, productId);
    }

    @Override
    public Order save(Order order) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(order)));
    }
}
