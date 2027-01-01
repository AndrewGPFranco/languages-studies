package com.agpf.languages.studies.infrastructure.adapter.out.ai.ollama;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.ai.AbstractAiAdapter;
import com.agpf.languages.studies.infrastructure.adapter.out.ai.ollama.vo.OllamaRequestVO;
import com.agpf.languages.studies.infrastructure.adapter.out.ai.ollama.vo.OllamaResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Slf4j
@Component
@ConditionalOnProperty(name = "ia.local", havingValue = "true")
public class OllamaLyricsAnalyzerAdapter extends AbstractAiAdapter implements LyricsAnalyzerPort {

    private static final OllamaRequestVO.FormatSchema FORMAT_SCHEMA_TRANSLATE = OllamaRequestVO.translateSchema();
    private static final OllamaRequestVO.FormatSchema FORMAT_SCHEMA_LYRICS = OllamaRequestVO.lyricsAnalysisSchema();

    private final RestClient restClient;
    private final JsonMapper jsonMapper;
    private final OllamaProperties ollamaProperties;

    public OllamaLyricsAnalyzerAdapter(@Qualifier("restClientOllama") RestClient restClient, JsonMapper jsonMapper, OllamaProperties ollamaProperties) {
        this.restClient = restClient;
        this.jsonMapper = jsonMapper;
        this.ollamaProperties = ollamaProperties;
    }

    private void validateProperties() {
        if (ollamaProperties.url() == null || ollamaProperties.url().isBlank())
            throw new IllegalStateException("A propriedade ollama.url não está configurada.");

        if (ollamaProperties.model() == null || ollamaProperties.model().isBlank())
            throw new IllegalStateException("A propriedade ollama.model não está configurada.");
    }

    @Override
    @Retryable(
            includes = {
                    HttpServerErrorException.class,
                    ResourceAccessException.class
            },
            maxRetries = 3,
            delay = 1000,
            multiplier = 2
    )
    public LyricsAnalysis analyze(Lyrics lyrics, String songName) {
        validateProperties();

        OllamaRequestVO request = OllamaRequestVO.of(
                ollamaProperties.model(),
                SYSTEM_INSTRUCTION,
                lyrics.content(),
                FORMAT_SCHEMA_LYRICS
        );

        long startNanos = System.nanoTime();
        log.info("Iniciando processamento via Ollama ({}) para a música: {}", ollamaProperties.model(), sanitizeForLog(songName));

        OllamaResponseVO response = restClient.post()
                .uri(ollamaProperties.url())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaResponseVO.class);

        Duration elapsed = Duration.ofNanos(System.nanoTime() - startNanos);
        log.info("Chamada à API do Ollama levou: {}", formatElapsed(elapsed));

        if (response == null)
            throw new IllegalStateException("Resposta nula recebida da API do Ollama.");

        JsonNode validatedJson = jsonMapper.readTree(response.content());
        JsonNode blocos = validatedJson.get("blocos");
        if (blocos == null || !blocos.isArray() || blocos.isEmpty())
            throw new IllegalStateException("Resposta do Ollama não contém o campo 'blocos' válido.");

        String normalizedJson = jsonMapper.writeValueAsString(validatedJson);
        return new LyricsAnalysis(normalizedJson);
    }

    @Override
    public AiModelType modelType() {
        return AiModelType.OLLAMA;
    }

    @Override
    @Retryable(
            includes = {
                    HttpServerErrorException.class,
                    ResourceAccessException.class
            },
            maxRetries = 3,
            delay = 1000,
            multiplier = 2
    )
    public String translateExcerpt(String excerpt) {
        validateProperties();

        OllamaRequestVO request = OllamaRequestVO.of(
                ollamaProperties.model(),
                TRANSLATE_INSTRUCTION,
                excerpt,
                FORMAT_SCHEMA_TRANSLATE
        );

        long startNanos = System.nanoTime();
        log.info("Iniciando tradução via Ollama ({})", ollamaProperties.model());

        OllamaResponseVO response = restClient.post()
                .uri(ollamaProperties.url())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(OllamaResponseVO.class);

        Duration elapsed = Duration.ofNanos(System.nanoTime() - startNanos);
        log.info("Chamada de tradução à API do Ollama levou: {}", formatElapsed(elapsed));

        if (response == null)
            throw new IllegalStateException("Resposta nula recebida da API do Ollama.");

        JsonNode validatedJson = jsonMapper.readTree(response.content());
        JsonNode traducao = validatedJson.get("traducao");
        if (traducao == null || !traducao.isString() || traducao.asString().isBlank())
            throw new IllegalStateException("Resposta do Ollama não contém o campo 'traducao' válido.");

        return traducao.asString();
    }
}
