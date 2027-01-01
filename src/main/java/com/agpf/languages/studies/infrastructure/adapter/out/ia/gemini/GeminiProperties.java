package com.agpf.languages.studies.infrastructure.adapter.out.ia.gemini;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "gemini")
public record GeminiProperties(String apiKey, String url) {
}
