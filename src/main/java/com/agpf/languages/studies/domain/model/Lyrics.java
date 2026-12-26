package com.agpf.languages.studies.domain.model;

import com.agpf.languages.studies.domain.enums.LanguageType;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Objects;

public record Lyrics(String content) {

    public Lyrics {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("A letra da música não pode ser vazia.");
    }

    public String normalized() {
        return content.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public String sha256Hash(LanguageType language) {
        Objects.requireNonNull(language, "O idioma não pode ser nulo.");
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encoded = digest.digest((language.name() + ":" + normalized()).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", e);
        }
    }
}
