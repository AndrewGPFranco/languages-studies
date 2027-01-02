package com.agpf.languages.studies.infrastructure.security;

import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.domain.enums.UserRole;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenProviderTest {

    @Test
    void shouldGenerateAndParseValidToken() {
        JwtProperties properties = new JwtProperties("test-secret-key-with-sufficient-length-256", 3600, "languages.studies");
        JwtTokenProvider provider = new JwtTokenProvider(properties);

        UUID userId = UUID.randomUUID();
        AuthenticatedUser user = new AuthenticatedUser(userId, "andrew", UserRole.USER);

        String token = provider.generateToken(user);
        Optional<AuthenticatedUser> parsed = provider.parseToken(token);

        assertThat(parsed).isPresent();
        assertThat(parsed.get()).isEqualTo(user);
    }

    @Test
    void shouldRejectTokenSignedWithDifferentSecret() {
        JwtTokenProvider issuerA = new JwtTokenProvider(new JwtProperties("secret-a-with-sufficient-length-256", 3600, "languages.studies"));
        JwtTokenProvider issuerB = new JwtTokenProvider(new JwtProperties("secret-b-with-sufficient-length-256", 3600, "languages.studies"));

        String token = issuerA.generateToken(new AuthenticatedUser(UUID.randomUUID(), "andrew", UserRole.USER));

        assertThat(issuerB.parseToken(token)).isEmpty();
        assertThat(issuerB.parseToken("invalid.token.value")).isEmpty();
        assertThat(issuerB.parseToken("   ")).isEmpty();
        assertThat(issuerB.parseToken(null)).isEmpty();
    }
}
