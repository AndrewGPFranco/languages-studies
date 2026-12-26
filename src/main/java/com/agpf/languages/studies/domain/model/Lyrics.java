package com.agpf.languages.studies.domain.model;

public record Lyrics(String content) {

    public Lyrics {
        if (content == null || content.isBlank())
            throw new IllegalArgumentException("A letra da música não pode ser vazia.");
    }
}
