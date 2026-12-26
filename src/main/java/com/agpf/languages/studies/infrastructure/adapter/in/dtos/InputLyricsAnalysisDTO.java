package com.agpf.languages.studies.infrastructure.adapter.in.dtos;

import com.agpf.languages.studies.domain.model.Lyrics;

public record InputLyricsAnalysisDTO(
        String songName,
        Lyrics lyrics,
        String username
) {
}
