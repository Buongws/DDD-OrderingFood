package com.foodordering.identity.application;

import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import java.time.Duration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoginUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenIssuer tokenIssuer;
    private final Duration accessTokenExpiration;

    public LoginUseCase(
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

    @Transactional(readOnly = true)
    public AuthResult login(String email, String rawPassword) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenIssuer.issueAccessToken(user);
        return new AuthResult(toProfile(user), accessToken, "Bearer", accessTokenExpiration.toSeconds());
    }

    private UserProfile toProfile(User user) {
        return new UserProfile(user.id(), user.email(), user.fullName(), user.role());
    }
}
