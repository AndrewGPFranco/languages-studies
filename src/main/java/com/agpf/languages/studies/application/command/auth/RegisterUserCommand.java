package com.agpf.languages.studies.application.command.auth;

import java.util.Locale;
import java.util.regex.Pattern;

public record RegisterUserCommand(
        String username,
        String email,
        String password
) {
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 25;
    public static final int MAX_EMAIL_LENGTH = 120;
    public static final int MIN_PASSWORD_LENGTH = 6;
    public static final int MAX_PASSWORD_LENGTH = 100;

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9._-]+$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public RegisterUserCommand {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("O username não pode ser vazio.");

        username = username.trim();
        if (username.length() < MIN_USERNAME_LENGTH || username.length() > MAX_USERNAME_LENGTH)
            throw new IllegalArgumentException("O username deve ter entre " + MIN_USERNAME_LENGTH + " e " + MAX_USERNAME_LENGTH + " caracteres.");
        if (!USERNAME_PATTERN.matcher(username).matches())
            throw new IllegalArgumentException("O username deve conter apenas letras, números, ponto, hífen ou underscore.");

        if (email == null || email.isBlank())
            throw new IllegalArgumentException("O e-mail não pode ser vazio.");

        email = email.trim().toLowerCase(Locale.ROOT);
        if (email.length() > MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matcher(email).matches())
            throw new IllegalArgumentException("O e-mail informado é inválido.");

        if (password == null || password.isBlank())
            throw new IllegalArgumentException("A senha não pode ser vazia.");
        if (password.length() < MIN_PASSWORD_LENGTH || password.length() > MAX_PASSWORD_LENGTH)
            throw new IllegalArgumentException("A senha deve ter entre " + MIN_PASSWORD_LENGTH + " e " + MAX_PASSWORD_LENGTH + " caracteres.");
    }
}
