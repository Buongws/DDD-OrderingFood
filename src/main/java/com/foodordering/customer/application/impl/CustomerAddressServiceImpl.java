package com.foodordering.customer.application.impl;

import com.foodordering.customer.application.CustomerAddressService;
import com.foodordering.customer.domain.CustomerAddress;
import com.foodordering.customer.domain.CustomerAddressNotFoundException;
import com.foodordering.customer.domain.CustomerAddressRepository;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerAddressServiceImpl implements CustomerAddressService {

    private final UserRepository userRepository;
    private final CustomerAddressRepository addressRepository;

    public CustomerAddressServiceImpl(UserRepository userRepository, CustomerAddressRepository addressRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerAddress> listAddresses(String email) {
        User user = currentUser(email);
        return addressRepository.findAllByUserId(user.id());
    }

    @Override
    @Transactional
    public CustomerAddress createAddress(
            String email,
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        User user = currentUser(email);
        boolean firstAddress = addressRepository.countByUserId(user.id()) == 0;
        CustomerAddress address = CustomerAddress.create(
                user.id(),
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitude,
                longitude,
                firstAddress
        );
        return addressRepository.save(address);
    }

    @Override
    @Transactional
    public CustomerAddress updateAddress(
            String email,
            Long addressId,
            String recipientName,
            String phoneNumber,
            String streetAddress,
            String ward,
            String district,
            String city,
            BigDecimal latitude,
            BigDecimal longitude
    ) {
        User user = currentUser(email);
        CustomerAddress address = addressRepository.findByIdAndUserId(addressId, user.id())
                .orElseThrow(CustomerAddressNotFoundException::new);
        return addressRepository.save(address.update(
                recipientName,
                phoneNumber,
                streetAddress,
                ward,
                district,
                city,
                latitude,
                longitude
        ));
    }

    @Override
    @Transactional
    public void deleteAddress(String email, Long addressId) {
        User user = currentUser(email);
        CustomerAddress address = addressRepository.findByIdAndUserId(addressId, user.id())
                .orElseThrow(CustomerAddressNotFoundException::new);
        addressRepository.delete(address);
    }

    @Override
    @Transactional
    public CustomerAddress setDefaultAddress(String email, Long addressId) {
        User user = currentUser(email);
        CustomerAddress address = addressRepository.findByIdAndUserId(addressId, user.id())
                .orElseThrow(CustomerAddressNotFoundException::new);
        addressRepository.clearDefaultForUser(user.id());
        return addressRepository.save(address.markDefault());
    }

    private User currentUser(String email) {
        return userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
    }
}
