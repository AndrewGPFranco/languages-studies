package com.agpf.languages.studies.domain.port.out;

import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;

import java.util.Optional;

public interface TokenProviderPort {

    String generateToken(AuthenticatedUser user);

    Optional<AuthenticatedUser> parseToken(String token);

    long expirationSeconds();
}
