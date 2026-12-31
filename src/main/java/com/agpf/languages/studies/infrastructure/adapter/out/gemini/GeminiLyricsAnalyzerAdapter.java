package com.agpf.languages.studies.infrastructure.adapter.out.gemini;

import com.agpf.languages.studies.domain.enums.AiModelType;
import com.agpf.languages.studies.domain.model.lyrics.Lyrics;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiRequestVO;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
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
public class GeminiLyricsAnalyzerAdapter implements LyricsAnalyzerPort {

    private static final String SYSTEM_INSTRUCTION = """
            Você é um professor de inglês focado em listening para alunos brasileiros.
            Analise a letra de música fornecida agrupando-a por estrofes (em vez de um bloco por linha).
            Seja conciso e direto: use frases curtas na tradução natural para o português do Brasil,
            destaque apenas expressões idiomáticas, gírias ou phrasal verbs relevantes e dê uma
            dica prática e objetiva de escuta (connected speech, reduções, flap T ou pronúncia difícil).

            Responda exclusivamente em JSON válido seguindo exatamente esta estrutura:
            {
              "blocos": [
                {
                  "original": "estrofe original em inglês",
                  "traducao": "tradução natural e direta em português",
                  "expressao": "explicação breve de expressões ou vocabulário do trecho",
                  "dica_escuta": "dica curta e prática de listening para brasileiros"
                }
              ]
            }
            """;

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

    private static String sanitizeForLog(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", " ");
    }

    private static String formatElapsed(Duration duration) {
        long totalSeconds = duration.toSeconds();
        if (totalSeconds >= 60)
            return String.format("%dm %ds", totalSeconds / 60, totalSeconds % 60);

        return String.format("%d ms", duration.toMillis());
    }
}
