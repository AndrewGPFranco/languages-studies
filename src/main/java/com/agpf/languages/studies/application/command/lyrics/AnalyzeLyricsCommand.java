package com.agpf.languages.studies.application.command.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.Lyrics;

import java.util.Objects;
import java.util.UUID;

public record AnalyzeLyricsCommand(String songName, Lyrics lyrics, UUID userId) {

    public static final int MAX_SONG_NAME_LENGTH = 50;

    public AnalyzeLyricsCommand {
        if (songName == null || songName.isBlank())
            throw new IllegalArgumentException("O nome da música não pode ser vazio.");

        songName = songName.trim();
        if (songName.length() > MAX_SONG_NAME_LENGTH)
            throw new IllegalArgumentException("O nome da música deve ter no máximo " + MAX_SONG_NAME_LENGTH + " caracteres.");

        Objects.requireNonNull(lyrics, "A letra da música não pode ser nula.");
        Objects.requireNonNull(userId, "O usuário não pode ser nulo.");
    }
}
