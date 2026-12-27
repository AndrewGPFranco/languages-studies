package com.agpf.languages.studies.infrastructure.adapter.in.web.dto;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsCommand;

public record AnalyzeLyricsRequest(
        String songName,
        String lyrics,
        String username
) {
    public AnalyzeLyricsCommand toCommand() {
        return new AnalyzeLyricsCommand(songName, new Lyrics(lyrics), username);
    }
}
