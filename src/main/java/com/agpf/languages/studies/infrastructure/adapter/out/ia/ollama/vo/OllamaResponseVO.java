package com.agpf.languages.studies.infrastructure.adapter.out.ia.ollama.vo;

public record OllamaResponseVO(Message message) {

    public record Message(String role, String content) {
    }

    public String content() {
        if (message == null || message.content() == null || message.content().isBlank())
            throw new IllegalStateException("Resposta vazia do Ollama: nenhum conteúdo retornado.");

        return message.content();
    }
}
