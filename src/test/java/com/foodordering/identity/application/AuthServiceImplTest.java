package com.foodordering.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.foodordering.identity.application.AccountTokenProperties;
import com.foodordering.identity.application.dto.UserProfile;
import com.foodordering.identity.application.impl.AuthServiceImpl;
import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.PasswordResetTokenRepository;
import com.foodordering.identity.domain.RefreshTokenRepository;
import com.foodordering.identity.domain.Role;
import com.foodordering.identity.domain.User;
import com.foodordering.identity.domain.UserRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenIssuer tokenIssuer;

    @Mock
    private OpaqueTokenService opaqueTokenService;

    @Test
    void registerCustomerHashesPasswordAndDoesNotAllowRoleSelection() {
        AuthService authService = authService();
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return new User(1L, user.email(), user.passwordHash(), user.fullName(), user.role(), user.createdAt());
        });

        UserProfile profile = authService.registerCustomer(" CUSTOMER@example.com ", "secret123", "Customer One");

        assertThat(profile.role()).isEqualTo(Role.CUSTOMER);
        assertThat(profile.email()).isEqualTo("customer@example.com");
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().passwordHash()).isEqualTo("$2a$encoded");
    }

    @Test
    void registerCustomerRejectsDuplicateEmail() {
        AuthService authService = authService();
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerCustomer("customer@example.com", "secret123", "Customer One"))
                .isInstanceOf(DuplicateEmailException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginRejectsInvalidPassword() {
        AuthService authService = authService();
        User user = new User(1L, "customer@example.com", "$2a$hash", "Customer One", Role.CUSTOMER, Instant.now());
        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "$2a$hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("customer@example.com", "wrong-password"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    private AuthService authService() {
        return new AuthServiceImpl(
                userRepository,
                refreshTokenRepository,
                passwordResetTokenRepository,
                passwordEncoder,
                tokenIssuer,
                opaqueTokenService,
                new AccountTokenProperties(Duration.ofDays(14), Duration.ofMinutes(15)),
                Duration.ofHours(1)
        );
    }
}
