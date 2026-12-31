package com.agpf.languages.studies.application.command.cards;

import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.enums.SourceCardType;

import java.util.Objects;

public record MemoryCardCommand(
        String originalText,
        String translatedText,
        LanguageType language,
        SourceCardType sourceCard,
        boolean forStudies,
        String username
) {

    public static final int MAX_TEXT_LENGTH = 500;
    public static final int MAX_USERNAME_LENGTH = 25;

    public MemoryCardCommand {
        originalText = requireText(originalText, "texto original", MAX_TEXT_LENGTH);
        translatedText = requireText(translatedText, "texto traduzido", MAX_TEXT_LENGTH);

        Objects.requireNonNull(language, "O idioma não pode ser nulo.");
        Objects.requireNonNull(sourceCard, "A origem do card não pode ser nula.");

        username = requireText(username, "username", MAX_USERNAME_LENGTH);
    }

    private static String requireText(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank())
            throw new IllegalArgumentException("O " + fieldName + " não pode ser vazio.");

        String trimmed = value.trim();
        if (trimmed.length() > maxLength)
            throw new IllegalArgumentException("O " + fieldName + " deve ter no máximo " + maxLength + " caracteres.");

        return trimmed;
    }
}
