package com.agpf.languages.studies.domain.model.lyrics;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsCommand;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record ProcessedLyrics(UUID id, String songName, LyricsAnalysis analysis, LanguageType language,
                              AiModelType aiModel, String lyricsHash, String username, Instant createdAt, Instant updatedAt) {

    public ProcessedLyrics {
        if (songName == null || songName.isBlank())
            throw new IllegalArgumentException("O nome da música não pode ser vazio.");

        if (songName.length() > AnalyzeLyricsCommand.MAX_SONG_NAME_LENGTH)
            throw new IllegalArgumentException("O nome da música deve ter no máximo " + AnalyzeLyricsCommand.MAX_SONG_NAME_LENGTH + " caracteres.");

        Objects.requireNonNull(analysis, "A análise não pode ser nula.");
        Objects.requireNonNull(language, "O idioma não pode ser nulo.");
        Objects.requireNonNull(aiModel, "O modelo de IA não pode ser nulo.");

        if (lyricsHash == null || lyricsHash.isBlank())
            throw new IllegalArgumentException("O hash da letra não pode ser vazio.");

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("O username não pode ser vazio.");

        if (username.length() > AnalyzeLyricsCommand.MAX_USERNAME_LENGTH)
            throw new IllegalArgumentException("O username deve ter no máximo " + AnalyzeLyricsCommand.MAX_USERNAME_LENGTH + " caracteres.");
    }

    public static ProcessedLyrics create(String songName, LyricsAnalysis analysis, LanguageType language, AiModelType aiModel, String lyricsHash, String username) {
        return new ProcessedLyrics(null, songName, analysis, language, aiModel, lyricsHash, username, null, null);
    }
}
