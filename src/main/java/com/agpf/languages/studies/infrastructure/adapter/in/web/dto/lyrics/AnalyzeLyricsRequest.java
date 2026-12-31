package com.agpf.languages.studies.infrastructure.adapter.in.web.dto.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsCommand;

public record AnalyzeLyricsRequest(
        String songName,
        String lyrics,
        String username
) {
    public AnalyzeLyricsCommand toCommand() {
        return new AnalyzeLyricsCommand(songName, new Lyrics(lyrics), username);
    }
}
