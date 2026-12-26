package com.agpf.languages.studies.records.gemini;

public record GeminiRequest(
        String role,
        String part,
        int thinkingBudget,
        String responseMimeType,
        String systemInstruction
) {
}
