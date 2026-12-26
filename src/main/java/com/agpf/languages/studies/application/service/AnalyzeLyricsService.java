package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;

import java.util.Objects;

public class AnalyzeLyricsService implements AnalyzeLyricsUseCase {

    private final LyricsAnalyzerPort lyricsAnalyzerPort;

    public AnalyzeLyricsService(LyricsAnalyzerPort lyricsAnalyzerPort) {
        this.lyricsAnalyzerPort = Objects.requireNonNull(lyricsAnalyzerPort, "lyricsAnalyzerPort não pode ser nulo.");
    }

    @Override
    public LyricsAnalysis execute(Lyrics lyrics) {
        Objects.requireNonNull(lyrics, "lyrics não pode ser nulo.");
        return lyricsAnalyzerPort.analyze(lyrics);
    }
}
