package com.agpf.languages.studies.application.service.lyrics;

import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.port.out.repositories.lyrics.ProcessedLyricsRepository;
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
    public LyricsAnalysis execute(AnalyzeLyricsCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        LanguageType language = LanguageType.ENGLISH;
        String lyricsHash = command.lyrics().sha256Hash(language);

        Optional<ProcessedLyrics> cached = processedLyricsRepository.findByLyricsHash(lyricsHash);
        if (cached.isPresent()) {
            log.info("Utilizada análise do banco para a música: {}", sanitizeForLog(command.songName()));
            return cached.get().analysis();
        }

        LyricsAnalysis analysis = lyricsAnalyzerPort.analyze(command.lyrics(), command.songName());

        ProcessedLyrics processedLyrics = ProcessedLyrics.create(
                command.songName(),
                analysis,
                language,
                lyricsAnalyzerPort.modelType(),
                lyricsHash,
                command.username()
        );
        ProcessedLyrics saved = processedLyricsRepository.save(processedLyrics);

        return saved.analysis();
    }

    @Override
    public Optional<LyricsAnalysis> getLyricsBySongNameIfExists(String songName) {
        if (songName == null || songName.isBlank())
            return Optional.empty();

        return processedLyricsRepository.findBySongName(songName.trim());
    }

    private static String sanitizeForLog(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", " ");
    }
}
