package com.agpf.languages.studies.infrastructure.adapter.out.ai.ollama.vo;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public record OllamaRequestVO(
        String model,
        boolean stream,
        List<Message> messages,
        FormatSchema format
) {
    public record Message(String role, String content) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FormatSchema(
            String type,
            Map<String, FormatSchema> properties,
            FormatSchema items,
            List<String> required
    ) {
        public static FormatSchema string() {
            return new FormatSchema("string", null, null, null);
        }

        public static FormatSchema array(FormatSchema items) {
            return new FormatSchema("array", null, items, null);
        }

        public static FormatSchema object(Map<String, FormatSchema> properties, List<String> required) {
            return new FormatSchema("object", properties, null, required);
        }
    }

    public static OllamaRequestVO of(
            String model,
            String systemInstruction,
            String userContent,
            FormatSchema format
    ) {
        return new OllamaRequestVO(
                model,
                false,
                List.of(
                        new Message("system", systemInstruction),
                        new Message("user", userContent)
                ),
                format
        );
    }

    public static FormatSchema translateSchema() {
        return FormatSchema.object(
                Map.of("traducao", FormatSchema.string()),
                List.of("traducao")
        );
    }

    public static FormatSchema lyricsAnalysisSchema() {
        Map<String, FormatSchema> blockProperties = new LinkedHashMap<>();
        blockProperties.put("original", FormatSchema.string());
        blockProperties.put("traducao", FormatSchema.string());
        blockProperties.put("expressao", FormatSchema.string());
        blockProperties.put("dica_escuta", FormatSchema.string());

        FormatSchema blockSchema = FormatSchema.object(
                blockProperties,
                List.of("original", "traducao", "expressao", "dica_escuta")
        );

        return FormatSchema.object(
                Map.of("blocos", FormatSchema.array(blockSchema)),
                List.of("blocos")
        );
    }
}
