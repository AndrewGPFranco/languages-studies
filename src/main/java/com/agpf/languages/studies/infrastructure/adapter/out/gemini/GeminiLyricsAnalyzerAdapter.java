package com.agpf.languages.studies.infrastructure.adapter.out.gemini;

import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.domain.utils.TempoUtils;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiRequestVO;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiResponseVO;
import com.google.common.base.Stopwatch;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;

@Slf4j
@Component
@RequiredArgsConstructor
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

    private final GeminiProperties properties;
    private final JsonMapper jsonMapper;
    private final @Qualifier("restClientGemini") RestClient restClient;

    @Override
    @Retryable(
            includes = {HttpServerErrorException.class, ResourceAccessException.class, JacksonException.class},
            maxRetries = 3,
            delay = 1000,
            multiplier = 2
    )
    public LyricsAnalysis analyze(InputLyricsAnalysisDTO input) {
        if (properties.apiKey() == null || properties.apiKey().isBlank())
            throw new IllegalStateException("A variável GEMINI_KEY não está configurada no arquivo .env.");

        GeminiRequestVO request = GeminiRequestVO.of(
                "user",
                input.lyrics().content(),
                0,
                MediaType.APPLICATION_JSON_VALUE,
                RESPONSE_SCHEMA,
                SYSTEM_INSTRUCTION
        );

        Stopwatch timer = Stopwatch.createStarted();
        log.info("Iniciando processamento para a música: {}", input.songName());

        GeminiResponseVO response = restClient.post()
                .uri(properties.url())
                .header("x-goog-api-key", properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GeminiResponseVO.class);

        Duration elapsed = timer.elapsed();
        log.info("Chamada a API do Gemini levou: {}", TempoUtils.formatTimer(elapsed));

        if (response == null)
            throw new IllegalStateException("Resposta nula recebida da API do Gemini.");

        JsonNode validatedJson = jsonMapper.readTree(response.firstText());
        String normalizedJson = jsonMapper.writeValueAsString(validatedJson);

        return new LyricsAnalysis(normalizedJson);
    }
}
