package com.agpf.languages.studies.application.command.auth;

public record LoginCommand(
        String username,
        String password
) {
    public LoginCommand {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("O usuário ou e-mail não pode ser vazio.");

        username = username.trim();

        if (password == null || password.isBlank())
            throw new IllegalArgumentException("A senha não pode ser vazia.");
    }
}
