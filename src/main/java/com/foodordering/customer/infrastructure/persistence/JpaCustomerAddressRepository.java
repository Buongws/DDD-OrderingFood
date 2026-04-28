package com.foodordering.customer.infrastructure.persistence;

import com.foodordering.customer.domain.CustomerAddress;
import com.foodordering.customer.domain.CustomerAddressRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class JpaCustomerAddressRepository implements CustomerAddressRepository {

    private final SpringDataCustomerAddressRepository springDataRepository;
    private final CustomerAddressPersistenceMapper mapper;

    public JpaCustomerAddressRepository(
            SpringDataCustomerAddressRepository springDataRepository,
            CustomerAddressPersistenceMapper mapper
    ) {
        this.springDataRepository = springDataRepository;
        this.mapper = mapper;
    }

    @Override
    public List<CustomerAddress> findAllByUserId(Long userId) {
        return springDataRepository.findAllByUserIdOrderByDefaultAddressDescCreatedAtAsc(userId)
                .stream()
                .map(mapper::toDomain)
                .toList();
    }

    @Override
    public Optional<CustomerAddress> findByIdAndUserId(Long id, Long userId) {
        return springDataRepository.findByIdAndUserId(id, userId)
                .map(mapper::toDomain);
    }

    @Override
    public long countByUserId(Long userId) {
        return springDataRepository.countByUserId(userId);
    }

    @Override
    public void clearDefaultForUser(Long userId) {
        springDataRepository.clearDefaultForUser(userId, Instant.now());
    }

    @Override
    public CustomerAddress save(CustomerAddress address) {
        return mapper.toDomain(springDataRepository.save(mapper.toEntity(address)));
    }

    @Override
    public void delete(CustomerAddress address) {
        springDataRepository.delete(mapper.toEntity(address));
    }
}
