package com.agpf.languages.studies.domain.port.in;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;

import java.util.Optional;

public interface AnalyzeLyricsUseCase {

    LyricsAnalysis execute(InputLyricsAnalysisDTO dto);

    Optional<String> getLyricsBySongNameIfExists(String songName);
}
