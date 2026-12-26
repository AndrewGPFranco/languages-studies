package com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo;

import java.util.List;

public record GeminiRequestVO(
        SystemInstruction systemInstruction,
        List<Content> contents,
        GenerationConfig generationConfig
) {
    public record SystemInstruction(List<Part> parts) {
    }

    public record Content(String role, List<Part> parts) {
    }

    public record Part(String text) {
    }

    public record GenerationConfig(String responseMimeType, ThinkingConfig thinkingConfig) {
    }

    public record ThinkingConfig(int thinkingBudget) {
    }

    public static GeminiRequestVO of(String role, String text, int thinkingBudget, String responseMimeType, String systemInstruction) {
        return new GeminiRequestVO(
                new SystemInstruction(List.of(new Part(systemInstruction))),
                List.of(new Content(role, List.of(new Part(text)))),
                new GenerationConfig(responseMimeType, new ThinkingConfig(thinkingBudget))
        );
    }
}
