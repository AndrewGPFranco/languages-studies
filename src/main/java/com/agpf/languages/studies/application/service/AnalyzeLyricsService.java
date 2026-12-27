package com.agpf.languages.studies.application.service;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.port.out.repositories.ProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;
import java.util.Optional;

@Slf4j
public class AnalyzeLyricsService implements AnalyzeLyricsUseCase {

    private final LyricsAnalyzerPort lyricsAnalyzerPort;
    private final ProcessedLyricsRepository processedLyricsRepository;

    public AnalyzeLyricsService(LyricsAnalyzerPort lyricsAnalyzerPort, ProcessedLyricsRepository processedLyricsRepository) {
        this.lyricsAnalyzerPort = Objects.requireNonNull(lyricsAnalyzerPort, "lyricsAnalyzerPort não pode ser nulo.");
        this.processedLyricsRepository = Objects.requireNonNull(processedLyricsRepository, "processedLyricsRepository não pode ser nulo.");
    }

    @Override
    public LyricsAnalysis execute(InputLyricsAnalysisDTO dto) {
        Objects.requireNonNull(dto, "dto não pode ser nulo.");
        Objects.requireNonNull(dto.lyrics(), "lyrics não pode ser nulo.");

        LanguageType language = LanguageType.ENGLISH;
        String lyricsHash = dto.lyrics().sha256Hash(language);

        Optional<ProcessedLyrics> cached = processedLyricsRepository.findByLyricsHash(lyricsHash);
        if (cached.isPresent()) {
            log.info("Utilizado ánalise do banco para a música: {}", dto.songName());
            return cached.get().analysis();
        }

        LyricsAnalysis analysis = lyricsAnalyzerPort.analyze(dto);

        ProcessedLyrics processedLyrics = ProcessedLyrics.create(
                dto.songName(),
                analysis,
                language,
                AiModelType.GEMINI,
                lyricsHash,
                dto.username()
        );
        processedLyricsRepository.save(processedLyrics);

        return analysis;
    }

    @Override
    public Optional<String> getLyricsBySongNameIfExists(String songName) {
        return processedLyricsRepository.findBySongName(songName);
    }
}
