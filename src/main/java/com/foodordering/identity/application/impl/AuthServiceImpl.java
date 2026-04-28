package com.foodordering.identity.application.impl;

import com.foodordering.identity.application.AuthService;
import com.foodordering.identity.application.AccountTokenProperties;
import com.foodordering.identity.application.OpaqueTokenService;
import com.foodordering.identity.application.TokenIssuer;
import com.foodordering.identity.application.dto.AuthResult;
import com.foodordering.identity.application.dto.ForgotPasswordResult;
import com.foodordering.identity.application.dto.TokenRefreshResult;
import com.foodordering.identity.application.dto.UserProfile;
import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.InvalidTokenException;
import com.foodordering.identity.domain.PasswordResetToken;
import com.foodordering.identity.domain.PasswordResetTokenRepository;
import com.foodordering.identity.domain.RefreshToken;
import com.foodordering.identity.domain.RefreshTokenRepository;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserNotFoundException;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.shared.util.EmailNormalizer;
import java.time.Duration;
import java.time.Instant;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenIssuer tokenIssuer;
    private final OpaqueTokenService opaqueTokenService;
    private final AccountTokenProperties accountTokenProperties;
    private final Duration accessTokenExpiration;

    public AuthServiceImpl(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            TokenIssuer tokenIssuer,
            OpaqueTokenService opaqueTokenService,
            AccountTokenProperties accountTokenProperties,
            Duration accessTokenExpiration
    ) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenIssuer = tokenIssuer;
        this.opaqueTokenService = opaqueTokenService;
        this.accountTokenProperties = accountTokenProperties;
        this.accessTokenExpiration = accessTokenExpiration;
    }

    @Override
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

    @Override
    @Transactional
    public AuthResult login(String email, String rawPassword) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = tokenIssuer.issueAccessToken(user);
        String refreshToken = opaqueTokenService.generateToken();
        refreshTokenRepository.save(RefreshToken.create(
                user.id(),
                opaqueTokenService.hash(refreshToken),
                Instant.now().plus(accountTokenProperties.refreshTokenExpiration())
        ));
        return new AuthResult(toProfile(user), accessToken, refreshToken, "Bearer", accessTokenExpiration.toSeconds());
    }

    @Override
    @Transactional(readOnly = true)
    public TokenRefreshResult refresh(String refreshToken) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(opaqueTokenService.hash(refreshToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));
        if (!storedToken.isUsable(Instant.now())) {
            throw new InvalidTokenException("Refresh token is expired or revoked");
        }

        User user = userRepository.findById(storedToken.userId())
                .orElseThrow(() -> new UserNotFoundException("id=" + storedToken.userId()));
        return new TokenRefreshResult(
                tokenIssuer.issueAccessToken(user),
                "Bearer",
                accessTokenExpiration.toSeconds()
        );
    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(opaqueTokenService.hash(refreshToken))
                .orElseThrow(() -> new InvalidTokenException("Refresh token is invalid"));
        refreshTokenRepository.save(storedToken.revoke(Instant.now()));
    }

    @Override
    @Transactional
    public ForgotPasswordResult requestPasswordReset(String email) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
        String resetToken = opaqueTokenService.generateToken();
        passwordResetTokenRepository.markActiveTokensUsedForUser(user.id(), Instant.now());
        passwordResetTokenRepository.save(PasswordResetToken.create(
                user.id(),
                opaqueTokenService.hash(resetToken),
                Instant.now().plus(accountTokenProperties.passwordResetTokenExpiration())
        ));
        return new ForgotPasswordResult(resetToken, accountTokenProperties.passwordResetTokenExpiration().toSeconds());
    }

    @Override
    @Transactional
    public void resetPassword(String resetToken, String newPassword) {
        PasswordResetToken storedToken = passwordResetTokenRepository.findByTokenHash(opaqueTokenService.hash(resetToken))
                .orElseThrow(() -> new InvalidTokenException("Password reset token is invalid"));
        if (!storedToken.isUsable(Instant.now())) {
            throw new InvalidTokenException("Password reset token is expired or already used");
        }

        User user = userRepository.findById(storedToken.userId())
                .orElseThrow(() -> new UserNotFoundException("id=" + storedToken.userId()));
        userRepository.save(user.changePassword(passwordEncoder.encode(newPassword)));
        passwordResetTokenRepository.save(storedToken.markUsed(Instant.now()));
        refreshTokenRepository.revokeActiveTokensForUser(user.id(), Instant.now());
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfile getCurrentProfile(String email) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
        return toProfile(user);
    }

    @Override
    @Transactional
    public UserProfile updateCurrentProfile(String email, String fullName) {
        User user = userRepository.findByEmail(EmailNormalizer.normalize(email))
                .orElseThrow(() -> new UserNotFoundException(email));
        return toProfile(userRepository.save(user.updateProfile(fullName)));
    }

    private UserProfile toProfile(User user) {
        return new UserProfile(user.id(), user.email(), user.fullName(), user.role());
    }
}
