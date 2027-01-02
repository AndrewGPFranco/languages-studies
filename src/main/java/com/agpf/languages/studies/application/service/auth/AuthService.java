package com.agpf.languages.studies.application.service.auth;

import com.agpf.languages.studies.application.command.auth.LoginCommand;
import com.agpf.languages.studies.application.command.auth.RegisterUserCommand;
import com.agpf.languages.studies.application.output.auth.AuthOutput;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.output.auth.UserOutput;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.exception.InvalidCredentialsException;
import com.agpf.languages.studies.domain.exception.UserAlreadyExistsException;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final PasswordEncoder passwordEncoder;
    private final JpaUserRepository userRepository;
    private final TokenProviderPort tokenProviderPort;

    @Transactional
    public AuthOutput register(RegisterUserCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        if (userRepository.existsByUsernameIgnoreCase(command.username()))
            throw new UserAlreadyExistsException("Já existe um usuário cadastrado com este username.");

        if (userRepository.existsByEmailIgnoreCase(command.email()))
            throw new UserAlreadyExistsException("Já existe um usuário cadastrado com este e-mail.");

        UserEntity entity = new UserEntity(
                command.username(),
                command.email(),
                passwordEncoder.encode(command.password()),
                UserRole.USER
        );

        UserEntity saved;
        try {
            saved = userRepository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            throw new UserAlreadyExistsException("Já existe um usuário cadastrado com este username ou e-mail.");
        }

        return issueToken(saved);
    }

    @Transactional(readOnly = true)
    public AuthOutput login(LoginCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        UserEntity user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(command.username(), command.username())
                .orElseThrow(() -> new InvalidCredentialsException("Credenciais inválidas."));

        if (!passwordEncoder.matches(command.password(), user.getPasswordHash()))
            throw new InvalidCredentialsException("Credenciais inválidas.");

        return issueToken(user);
    }

    @Transactional(readOnly = true)
    public UserOutput getCurrentUser(UUID userId) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new InvalidCredentialsException("Usuário autenticado não encontrado."));

        return UserOutput.from(user);
    }

    private AuthOutput issueToken(UserEntity user) {
        AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getUsername(), user.getRole());
        String token = tokenProviderPort.generateToken(principal);
        return AuthOutput.bearer(token, tokenProviderPort.expirationSeconds(), UserOutput.from(user));
    }
}
