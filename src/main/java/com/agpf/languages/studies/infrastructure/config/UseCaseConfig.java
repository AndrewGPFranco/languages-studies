package com.agpf.languages.studies.infrastructure.config;

import com.agpf.languages.studies.application.service.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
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
}
