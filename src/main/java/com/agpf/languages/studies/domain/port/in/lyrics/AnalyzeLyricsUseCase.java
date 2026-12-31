package com.agpf.languages.studies.domain.port.in.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;

import java.util.Optional;

public interface AnalyzeLyricsUseCase {

    LyricsAnalysis execute(AnalyzeLyricsCommand command);

    Optional<LyricsAnalysis> getLyricsBySongNameIfExists(String songName);
}
