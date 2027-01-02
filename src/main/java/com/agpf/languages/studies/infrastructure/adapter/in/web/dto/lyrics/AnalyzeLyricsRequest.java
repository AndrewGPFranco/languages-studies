package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.lyrics;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;

import java.util.UUID;

public record AnalyzeLyricsRequest(
        String songName,
        String lyrics
) {
    public AnalyzeLyricsCommand toCommand(UUID userId) {
        return new AnalyzeLyricsCommand(songName, new Lyrics(lyrics), userId);
    }
}
