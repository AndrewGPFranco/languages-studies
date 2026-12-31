package com.agpf.languages.studies.infrastructure.config;

simport com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.application.service.lyrics.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.port.in.cards.MemoryCardUseCase;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.port.out.MemoryCardPort;
import com.agpf.languages.studies.domain.port.out.repositories.cards.MemoryCardRepository;
import com.agpf.languages.studies.domain.port.out.repositories.lyrics.ProcessedLyricsRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public AnalyzeLyricsUseCase analyzeLyricsUseCase(
            LyricsAnalyzerPort lyricsAnalyzerPort,
            ProcessedLyricsRepository processedLyricsRepository
    ) {
        return new AnalyzeLyricsService(lyricsAnalyzerPort, processedLyricsRepository);
    }

    @Bean
    public MemoryCardUseCase memoryCardUseCase(MemoryCardPort port, MemoryCardRepository repo) {
        return new MemoryCardService(port, repo);
    }
}
