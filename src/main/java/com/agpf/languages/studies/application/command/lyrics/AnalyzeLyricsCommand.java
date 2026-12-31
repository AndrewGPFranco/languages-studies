package com.agpf.languages.studies.application.command.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.Lyrics;

import java.util.Objects;

public record AnalyzeLyricsCommand(String songName, Lyrics lyrics, String username) {

    public static final int MAX_USERNAME_LENGTH = 25;
    public static final int MAX_SONG_NAME_LENGTH = 50;

    public AnalyzeLyricsCommand {
        if (songName == null || songName.isBlank())
            throw new IllegalArgumentException("O nome da música não pode ser vazio.");

        songName = songName.trim();
        if (songName.length() > MAX_SONG_NAME_LENGTH)
            throw new IllegalArgumentException("O nome da música deve ter no máximo " + MAX_SONG_NAME_LENGTH + " caracteres.");

        Objects.requireNonNull(lyrics, "A letra da música não pode ser nula.");

        if (username == null || username.isBlank())
            throw new IllegalArgumentException("O username não pode ser vazio.");

        username = username.trim();
        if (username.length() > MAX_USERNAME_LENGTH)
            throw new IllegalArgumentException("O username deve ter no máximo " + MAX_USERNAME_LENGTH + " caracteres.");
    }
}
