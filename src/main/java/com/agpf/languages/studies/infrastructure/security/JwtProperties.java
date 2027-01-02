package com.agpf.languages.studies.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(
        String secret,
        long expirationSeconds,
        String issuer
) {
    public JwtProperties {
        if (secret == null || secret.isBlank())
            throw new IllegalArgumentException("security.jwt.secret deve ser configurado.");
        if (expirationSeconds <= 0)
            expirationSeconds = 86400;
        if (issuer == null || issuer.isBlank())
            issuer = "languages.studies";
    }
}
