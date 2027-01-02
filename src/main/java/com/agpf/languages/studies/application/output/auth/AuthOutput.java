package com.agpf.languages.studies.application.output.auth;

public record AuthOutput(
        String token,
        String tokenType,
        long expiresInSeconds,
        UserOutput user
) {
    public static AuthOutput bearer(String token, long expiresInSeconds, UserOutput user) {
        return new AuthOutput(token, "Bearer", expiresInSeconds, user);
    }
}
