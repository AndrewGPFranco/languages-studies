package com.agpf.languages.studies.infrastructure.adapter.out.ia.gemini;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.ia.AbstractAdapterIA;
import com.agpf.languages.studies.infrastructure.adapter.out.ia.gemini.vo.GeminiRequestVO;
import com.agpf.languages.studies.infrastructure.adapter.out.ia.gemini.vo.GeminiResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Slf4j
@Component
@ConditionalOnProperty(name = "ia.local", havingValue = "false", matchIfMissing = true)
public class GeminiLyricsAnalyzerAdapter extends AbstractAdapterIA implements LyricsAnalyzerPort {

    private static final GeminiRequestVO.ResponseSchema RESPONSE_SCHEMA = GeminiRequestVO.lyricsAnalysisSchema();

    private final JsonMapper jsonMapper;
    private final RestClient restClient;
    private final GeminiProperties properties;

    public GeminiLyricsAnalyzerAdapter(GeminiProperties properties, JsonMapper jsonMapper, @Qualifier("restClientGemini") RestClient restClient) {
        this.properties = properties;
        this.jsonMapper = jsonMapper;
        this.restClient = restClient;
    }

    @Override
    @Retryable(
            includes = {
                    HttpServerErrorException.class,
                    HttpClientErrorException.TooManyRequests.class,
                    ResourceAccessException.class
            },
            maxRetries = 3,
            delay = 1000,
            multiplier = 2
    )
    public LyricsAnalysis analyze(Lyrics lyrics, String songName) {
        if (properties.apiKey() == null || properties.apiKey().isBlank())
            throw new IllegalStateException("A variável GEMINI_KEY não está configurada no arquivo .env.");

        GeminiRequestVO request = GeminiRequestVO.of(
                "user",
                lyrics.content(),
                0,
                MediaType.APPLICATION_JSON_VALUE,
                RESPONSE_SCHEMA,
                SYSTEM_INSTRUCTION
        );

        long startNanos = System.nanoTime();
        log.info("Iniciando processamento para a música: {}", sanitizeForLog(songName));

        GeminiResponseVO response = restClient.post()
                .uri(properties.url())
                .header("x-goog-api-key", properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GeminiResponseVO.class);

        Duration elapsed = Duration.ofNanos(System.nanoTime() - startNanos);
        log.info("Chamada à API do Gemini levou: {}", formatElapsed(elapsed));

        if (response == null)
            throw new IllegalStateException("Resposta nula recebida da API do Gemini.");

        JsonNode validatedJson = jsonMapper.readTree(response.firstText());
        JsonNode blocos = validatedJson.get("blocos");
        if (blocos == null || !blocos.isArray() || blocos.isEmpty())
            throw new IllegalStateException("Resposta do Gemini não contém o campo 'blocos' válido.");

        String normalizedJson = jsonMapper.writeValueAsString(validatedJson);
        return new LyricsAnalysis(normalizedJson);
    }

    @Override
    public AiModelType modelType() {
        return AiModelType.GEMINI;
    }

    @Override
    public String translateExcerpt(String excertpt) {
        return "";
    }

}
