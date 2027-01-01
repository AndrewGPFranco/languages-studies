package com.agpf.languages.studies.application.service.lyrics;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics.JpaProcessedLyricsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyzeLyricsService {

    private final LyricsAnalyzerPort lyricsAnalyzerPort;
    private final JpaProcessedLyricsRepository processedLyricsRepository;

    public LyricsAnalysis execute(AnalyzeLyricsCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        LanguageType language = LanguageType.ENGLISH;
        String lyricsHash = command.lyrics().sha256Hash(language);

        Optional<ProcessedLyricsEntity> cached = processedLyricsRepository.findByLyricsHash(lyricsHash);
        if (cached.isPresent()) {
            log.info("Utilizada análise do banco para a música: {}", sanitizeForLog(command.songName()));
            return new LyricsAnalysis(cached.get().getAnalysis());
        }

        LyricsAnalysis analysis = lyricsAnalyzerPort.analyze(command.lyrics(), command.songName());

        ProcessedLyricsEntity entity = new ProcessedLyricsEntity(
                command.songName(),
                analysis.content(),
                language,
                lyricsAnalyzerPort.modelType(),
                lyricsHash,
                command.username()
        );
        ProcessedLyricsEntity saved = saveHandlingRaceCondition(entity);

        return new LyricsAnalysis(saved.getAnalysis());
    }

    public Optional<LyricsAnalysis> getLyricsBySongNameIfExists(String songName) {
        if (songName == null || songName.isBlank())
            return Optional.empty();

        return processedLyricsRepository.findFirstBySongNameIgnoreCaseOrderByCreatedAtDesc(songName.trim())
                .map(entity -> new LyricsAnalysis(entity.getAnalysis()));
    }

    private ProcessedLyricsEntity saveHandlingRaceCondition(ProcessedLyricsEntity entity) {
        try {
            return processedLyricsRepository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            return processedLyricsRepository.findByLyricsHash(entity.getLyricsHash())
                    .orElseThrow(() -> ex);
        }
    }

    private static String sanitizeForLog(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", " ");
    }

    public String translateExcerpt(String excerpt) {
        if (excerpt == null || excerpt.isBlank())
            throw new IllegalArgumentException("O trecho para tradução não pode ser vazio.");

        return lyricsAnalyzerPort.translateExcerpt(excerpt.trim());
    }

    public List<String> getTranslatedLyrics(int size, int page) {
        PageRequest pageRequest = PageRequest.of(page, size);
        return processedLyricsRepository.findAllSongNames(pageRequest);
    }
}
