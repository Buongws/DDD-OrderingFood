package com.foodordering.identity.application;

import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegisterUseCase(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserProfile registerCustomer(String email, String rawPassword, String fullName) {
        String normalizedEmail = EmailNormalizer.normalize(email);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        User saved = userRepository.save(User.registerCustomer(
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                fullName
        ));
        return toProfile(saved);
    }

    private UserProfile toProfile(User user) {
        return new UserProfile(user.id(), user.email(), user.fullName(), user.role());
    }
}
