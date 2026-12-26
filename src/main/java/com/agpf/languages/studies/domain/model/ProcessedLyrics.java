package com.agpf.languages.studies.domain.model;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record ProcessedLyrics(UUID id, String songName, LyricsAnalysis analysis, LanguageType language,
                              AiModelType aiModel, String lyricsHash, String username, LocalDateTime createdAt,
                              LocalDateTime updatedAt) {

    public ProcessedLyrics {
        if (songName == null || songName.isBlank())
            throw new IllegalArgumentException("O nome da música não pode ser vazio.");

        Objects.requireNonNull(analysis, "A análise não pode ser nula.");
        Objects.requireNonNull(language, "O idioma não pode ser nulo.");
        Objects.requireNonNull(aiModel, "O modelo de IA não pode ser nulo.");

        if (lyricsHash == null || lyricsHash.isBlank())
            throw new IllegalArgumentException("O hash da letra não pode ser vazio.");

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("O username não pode ser vazio.");
    }

    public static ProcessedLyrics create(String songName, LyricsAnalysis analysis, LanguageType language, AiModelType aiModel, String lyricsHash, String username) {
        return new ProcessedLyrics(null, songName, analysis, language, aiModel, lyricsHash, username, null, null);
    }
}
