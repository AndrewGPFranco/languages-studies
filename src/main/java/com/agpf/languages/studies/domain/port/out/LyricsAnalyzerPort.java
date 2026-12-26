package com.agpf.languages.studies.domain.port.out;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;

public interface LyricsAnalyzerPort {

    LyricsAnalysis analyze(InputLyricsAnalysisDTO input);
}
