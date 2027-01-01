package com.agpf.languages.studies.infrastructure.adapter.out.ia.ollama;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "ollama")
public record OllamaProperties(String url, String model) {
}
