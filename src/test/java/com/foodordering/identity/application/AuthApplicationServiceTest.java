package com.foodordering.identity.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.foodordering.identity.domain.DuplicateEmailException;
import com.foodordering.identity.domain.InvalidCredentialsException;
import com.foodordering.identity.domain.UserAccount;
import com.foodordering.identity.domain.UserRepository;
import com.foodordering.identity.domain.UserRole;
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
class AuthApplicationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenIssuer tokenIssuer;

    @Test
    void registerCustomerHashesPasswordAndDoesNotAllowRoleSelection() {
        AuthApplicationService service = new AuthApplicationService(
                userRepository,
                passwordEncoder,
                tokenIssuer,
                Duration.ofHours(1)
        );
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("$2a$encoded");
        when(userRepository.save(any(UserAccount.class))).thenAnswer(invocation -> {
            UserAccount user = invocation.getArgument(0);
            return new UserAccount(1L, user.email(), user.passwordHash(), user.fullName(), user.role(), user.createdAt());
        });

        UserProfile profile = service.registerCustomer(" CUSTOMER@example.com ", "secret123", "Customer One");

        assertThat(profile.role()).isEqualTo(UserRole.CUSTOMER);
        assertThat(profile.email()).isEqualTo("customer@example.com");
        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().passwordHash()).isEqualTo("$2a$encoded");
    }

    @Test
    void registerCustomerRejectsDuplicateEmail() {
        AuthApplicationService service = new AuthApplicationService(
                userRepository,
                passwordEncoder,
                tokenIssuer,
                Duration.ofHours(1)
        );
        when(userRepository.existsByEmail("customer@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.registerCustomer("customer@example.com", "secret123", "Customer One"))
                .isInstanceOf(DuplicateEmailException.class);
        verify(userRepository, never()).save(any());
    }

    @Test
    void loginRejectsInvalidPassword() {
        AuthApplicationService service = new AuthApplicationService(
                userRepository,
                passwordEncoder,
                tokenIssuer,
                Duration.ofHours(1)
        );
        UserAccount user = new UserAccount(1L, "customer@example.com", "$2a$hash", "Customer One", UserRole.CUSTOMER, Instant.now());
        when(userRepository.findByEmail("customer@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "$2a$hash")).thenReturn(false);

        assertThatThrownBy(() -> service.login("customer@example.com", "wrong-password"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
