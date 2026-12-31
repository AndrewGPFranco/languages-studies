package com.agpf.languages.studies.domain.model.lyrics;

public record LyricsAnalysis(String content) {

    public LyricsAnalysis {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("O resultado da análise não pode ser vazio.");
    }
}
