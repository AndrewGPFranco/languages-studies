package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.application.command.auth.LoginCommand;
import com.agpf.languages.studies.application.command.auth.RegisterUserCommand;
import com.agpf.languages.studies.application.output.auth.AuthOutput;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.service.auth.AuthService;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.exception.InvalidCredentialsException;
import com.agpf.languages.studies.domain.exception.UserAlreadyExistsException;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Test
    void shouldRegisterUserHashPasswordAndReturnBearerToken() {
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        TokenProviderPort tokenProvider = mock(TokenProviderPort.class);
        AuthService service = new AuthService(passwordEncoder, userRepository, tokenProvider);

        UUID savedId = UUID.randomUUID();
        when(userRepository.existsByUsernameIgnoreCase("andrew")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("andrew@example.com")).thenReturn(false);
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity entity = invocation.getArgument(0);
            entity.setId(savedId);
            return entity;
        });
        when(tokenProvider.generateToken(new AuthenticatedUser(savedId, "andrew", UserRole.USER))).thenReturn("jwt-token");
        when(tokenProvider.expirationSeconds()).thenReturn(86400L);

        AuthOutput result = service.register(new RegisterUserCommand("andrew", "Andrew@Example.com", "secret123"));

        assertThat(result.token()).isEqualTo("jwt-token");
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.expiresInSeconds()).isEqualTo(86400L);
        assertThat(result.user().id()).isEqualTo(savedId);
        assertThat(result.user().email()).isEqualTo("andrew@example.com");
        assertThat(result.user().role()).isEqualTo(UserRole.USER);
    }

    @Test
    void shouldRejectDuplicateUsernameOrEmail() {
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        TokenProviderPort tokenProvider = mock(TokenProviderPort.class);
        AuthService service = new AuthService(passwordEncoder, userRepository, tokenProvider);

        when(userRepository.existsByUsernameIgnoreCase("andrew")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new RegisterUserCommand("andrew", "andrew@example.com", "secret123")))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void shouldLoginWithValidCredentialsAndRejectInvalidPassword() {
        JpaUserRepository userRepository = mock(JpaUserRepository.class);
        TokenProviderPort tokenProvider = mock(TokenProviderPort.class);
        AuthService service = new AuthService(passwordEncoder, userRepository, tokenProvider);

        UUID userId = UUID.randomUUID();
        UserEntity user = new UserEntity("andrew", "andrew@example.com", passwordEncoder.encode("secret123"), UserRole.USER);
        user.setId(userId);

        when(userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase("andrew", "andrew"))
                .thenReturn(Optional.of(user));
        when(tokenProvider.generateToken(new AuthenticatedUser(userId, "andrew", UserRole.USER))).thenReturn("jwt-token");
        when(tokenProvider.expirationSeconds()).thenReturn(3600L);

        AuthOutput result = service.login(new LoginCommand("andrew", "secret123"));
        assertThat(result.token()).isEqualTo("jwt-token");

        assertThatThrownBy(() -> service.login(new LoginCommand("andrew", "wrong-password")))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
