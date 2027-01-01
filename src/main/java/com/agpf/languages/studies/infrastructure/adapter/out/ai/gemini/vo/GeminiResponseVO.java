package com.agpf.languages.studies.infrastructure.adapter.out.ai.gemini.vo;

import java.util.List;

public record GeminiResponseVO(List<Candidate> candidates) {

    public record Candidate(Content content) {
    }

    public record Content(List<Part> parts) {
    }

    public record Part(String text) {
    }

    public String firstText() {
        if (candidates == null || candidates.isEmpty())
            throw new IllegalStateException("Resposta vazia do Gemini: nenhum candidate retornado.");

        Content content = candidates.getFirst().content();
        if (content == null || content.parts() == null || content.parts().isEmpty())
            throw new IllegalStateException("Resposta vazia do Gemini: nenhuma part retornada.");

        return content.parts().getFirst().text();
    }
}
