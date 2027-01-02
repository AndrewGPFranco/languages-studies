package com.agpf.languages.studies.infrastructure.security;

import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.domain.enums.UserRole;
import com.agpf.languages.studies.domain.port.out.TokenProviderPort;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Component
public class JwtTokenProvider implements TokenProviderPort {

    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_USERNAME = "username";

    private final JwtProperties properties;
    private final Algorithm algorithm;
    private final JWTVerifier verifier;

    public JwtTokenProvider(JwtProperties properties) {
        this.properties = properties;
        this.algorithm = Algorithm.HMAC256(properties.secret());
        this.verifier = JWT.require(algorithm).withIssuer(properties.issuer()).build();
    }

    @Override
    public String generateToken(AuthenticatedUser user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(properties.expirationSeconds());

        return JWT.create()
                .withIssuer(properties.issuer())
                .withSubject(user.id().toString())
                .withClaim(CLAIM_USERNAME, user.username())
                .withClaim(CLAIM_ROLE, user.role().name())
                .withIssuedAt(now)
                .withExpiresAt(expiresAt)
                .sign(algorithm);
    }

    @Override
    public Optional<AuthenticatedUser> parseToken(String token) {
        if (token == null || token.isBlank())
            return Optional.empty();

        try {
            DecodedJWT decoded = verifier.verify(token);
            UUID userId = UUID.fromString(decoded.getSubject());
            String username = decoded.getClaim(CLAIM_USERNAME).asString();
            String roleName = decoded.getClaim(CLAIM_ROLE).asString();

            if (username == null || username.isBlank() || roleName == null || roleName.isBlank())
                return Optional.empty();

            UserRole role = UserRole.valueOf(roleName);
            return Optional.of(new AuthenticatedUser(userId, username, role));
        } catch (JWTVerificationException | IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    @Override
    public long expirationSeconds() {
        return properties.expirationSeconds();
    }
}
