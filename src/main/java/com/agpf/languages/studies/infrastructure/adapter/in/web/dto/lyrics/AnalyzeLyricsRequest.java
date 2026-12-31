package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.lyrics;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;

public record AnalyzeLyricsRequest(
        String songName,
        String lyrics,
        String username
) {
    public AnalyzeLyricsCommand toCommand() {
        return new AnalyzeLyricsCommand(songName, new Lyrics(lyrics), username);
    }
}
