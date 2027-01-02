package com.agpf.languages.studies.application.service.lyrics;

import com.agpf.languages.studies.application.command.lyrics.AnalyzeLyricsCommand;
import com.agpf.languages.studies.domain.enums.LanguageType;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.lyrics.ProcessedLyricsEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.entity.user.UserEntity;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.lyrics.JpaProcessedLyricsRepository;
import com.agpf.languages.studies.infrastructure.adapter.out.persistence.repository.user.JpaUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AnalyzeLyricsService {

    private final JpaUserRepository userRepository;
    private final LyricsAnalyzerPort lyricsAnalyzerPort;
    private final JpaProcessedLyricsRepository processedLyricsRepository;

    public LyricsAnalysis execute(AnalyzeLyricsCommand command) {
        Objects.requireNonNull(command, "command não pode ser nulo.");

        LanguageType language = LanguageType.ENGLISH;
        String lyricsHash = command.lyrics().sha256Hash(language);

        Optional<ProcessedLyricsEntity> cached = processedLyricsRepository.findByUserIdAndLyricsHash(command.userId(), lyricsHash);

        if (cached.isPresent()) {
            log.info("Utilizada análise do banco para a música: {}", sanitizeForLog(command.songName()));
            return new LyricsAnalysis(cached.get().getAnalysis());
        }

        LyricsAnalysis analysis = lyricsAnalyzerPort.analyze(command.lyrics(), command.songName());
        UserEntity userRef = userRepository.getReferenceById(command.userId());

        ProcessedLyricsEntity entity = new ProcessedLyricsEntity(
                command.songName(),
                analysis.content(),
                language,
                lyricsAnalyzerPort.modelType(),
                lyricsHash,
                userRef
        );
        ProcessedLyricsEntity saved = saveHandlingRaceCondition(entity, command.userId());

        return new LyricsAnalysis(saved.getAnalysis());
    }

    public Optional<LyricsAnalysis> getLyricsBySongNameIfExists(UUID userId, String songName) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");
        if (songName == null || songName.isBlank())
            return Optional.empty();

        return processedLyricsRepository
                .findFirstByUserIdAndSongNameIgnoreCaseOrderByCreatedAtDesc(userId, songName.trim())
                .map(entity -> new LyricsAnalysis(entity.getAnalysis()));
    }

    private ProcessedLyricsEntity saveHandlingRaceCondition(ProcessedLyricsEntity entity, UUID userId) {
        try {
            return processedLyricsRepository.save(entity);
        } catch (DataIntegrityViolationException ex) {
            return processedLyricsRepository.findByUserIdAndLyricsHash(userId, entity.getLyricsHash())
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

    public List<String> getTranslatedLyrics(UUID userId, int size, int page) {
        Objects.requireNonNull(userId, "userId não pode ser nulo.");
        PageRequest pageRequest = PageRequest.of(page, size);
        return processedLyricsRepository.findAllSongNamesByUserId(userId, pageRequest);
    }
}
