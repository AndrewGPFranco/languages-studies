package com.agpf.languages.studies.infrastructure.config;

import com.agpf.languages.studies.application.service.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public AnalyzeLyricsUseCase analyzeLyricsUseCase(LyricsAnalyzerPort lyricsAnalyzerPort) {
        return new AnalyzeLyricsService(lyricsAnalyzerPort);
    }
}
