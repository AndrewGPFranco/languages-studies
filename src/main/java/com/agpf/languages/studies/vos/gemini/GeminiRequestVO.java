package com.agpf.languages.studies.vos.gemini;

public record GeminiRequestVO(
        String role,
        String part,
        int thinkingBudget,
        String responseMimeType,
        String systemInstruction
) {
}
