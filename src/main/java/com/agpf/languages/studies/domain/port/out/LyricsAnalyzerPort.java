package com.agpf.languages.studies.domain.port.out;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;

public interface LyricsAnalyzerPort {

    LyricsAnalysis analyze(Lyrics lyrics, String songName);

    AiModelType modelType();
}
