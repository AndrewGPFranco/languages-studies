package com.agpf.languages.studies.domain.port.out;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;

public interface LyricsAnalyzerPort {

    LyricsAnalysis analyze(Lyrics lyrics, String songName);

    AiModelType modelType();

    String translateExcerpt(String excertpt);
}
