package com.agpf.languages.studies.infrastructure.adapter.out.ai.gemini.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record GenerationConfig(
            String responseMimeType,
            ResponseSchema responseSchema,
            ThinkingConfig thinkingConfig
    ) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ResponseSchema(
            String type,
            Map<String, ResponseSchema> properties,
            ResponseSchema items,
            List<String> required
    ) {
        public static ResponseSchema string() {
            return new ResponseSchema("STRING", null, null, null);
        }

        public static ResponseSchema array(ResponseSchema items) {
            return new ResponseSchema("ARRAY", null, items, null);
        }

        public static ResponseSchema object(Map<String, ResponseSchema> properties, List<String> required) {
            return new ResponseSchema("OBJECT", properties, null, required);
        }
    }

    public record ThinkingConfig(int thinkingBudget) {
    }

    public static GeminiRequestVO of(
            String role,
            String text,
            int thinkingBudget,
            String responseMimeType,
            ResponseSchema responseSchema,
            String systemInstruction
    ) {
        return new GeminiRequestVO(
                new SystemInstruction(List.of(new Part(systemInstruction))),
                List.of(new Content(role, List.of(new Part(text)))),
                new GenerationConfig(responseMimeType, responseSchema, new ThinkingConfig(thinkingBudget))
        );
    }

    public static ResponseSchema lyricsAnalysisSchema() {
        Map<String, ResponseSchema> blockProperties = new LinkedHashMap<>();
        blockProperties.put("original", ResponseSchema.string());
        blockProperties.put("traducao", ResponseSchema.string());
        blockProperties.put("expressao", ResponseSchema.string());
        blockProperties.put("dica_escuta", ResponseSchema.string());

        ResponseSchema blockSchema = ResponseSchema.object(
                blockProperties,
                List.of("original", "traducao", "expressao", "dica_escuta")
        );

        return ResponseSchema.object(
                Map.of("blocos", ResponseSchema.array(blockSchema)),
                List.of("blocos")
        );
    }

    public static ResponseSchema translateSchema() {
        return ResponseSchema.object(
                Map.of("traducao", ResponseSchema.string()),
                List.of("traducao")
        );
    }
}
