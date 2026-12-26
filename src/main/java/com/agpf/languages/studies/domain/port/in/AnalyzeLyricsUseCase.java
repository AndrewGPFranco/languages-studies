package com.agpf.languages.studies.domain.port.in;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;

public interface AnalyzeLyricsUseCase {

    LyricsAnalysis execute(Lyrics lyrics);
}
