package com.foodordering.identity.application;

import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.UserAccount;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import java.time.Duration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthApplicationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenIssuer tokenIssuer;
    private final Duration accessTokenExpiration;

    public AuthApplicationService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            TokenIssuer tokenIssuer,
            Duration accessTokenExpiration
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenIssuer = tokenIssuer;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    @Transactional
    public UserProfile registerCustomer(String email, String rawPassword, String fullName) {
        String normalizedEmail = EmailNormalizer.normalize(email);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        UserAccount saved = userRepository.save(UserAccount.registerCustomer(
                normalizedEmail,
                passwordEncoder.encode(rawPassword),
                fullName
        ));
        return toProfile(saved);
    }

    @Transactional(readOnly = true)
    public AuthResult login(String email, String rawPassword) {
        UserAccount user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenIssuer.issueAccessToken(user);
        return new AuthResult(toProfile(user), accessToken, "Bearer", accessTokenExpiration.toSeconds());
    }

    @Transactional(readOnly = true)
    public UserProfile getCurrentProfile(String email) {
        UserAccount user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
        return toProfile(user);
    }

    private UserProfile toProfile(UserAccount user) {
        return new UserProfile(user.id(), user.email(), user.fullName(), user.role());
    }
}
