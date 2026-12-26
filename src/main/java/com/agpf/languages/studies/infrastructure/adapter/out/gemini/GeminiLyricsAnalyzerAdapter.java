package com.agpf.languages.studies.infrastructure.adapter.out.gemini;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.out.LyricsAnalyzerPort;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiRequestVO;
import com.agpf.languages.studies.infrastructure.adapter.out.gemini.vo.GeminiResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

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

    private final RestClient restClient;
    private final GeminiProperties properties;

    public GeminiLyricsAnalyzerAdapter(@Qualifier("restClientGemini") RestClient restClient, GeminiProperties properties) {
        this.restClient = restClient;
        this.properties = properties;
    }

    @Override
    @Retryable(
            includes = {HttpServerErrorException.class, ResourceAccessException.class},
            maxRetries = 3,
            delay = 1000,
            multiplier = 2
    )
    public LyricsAnalysis analyze(Lyrics lyrics) {
        if (properties.apiKey() == null || properties.apiKey().isBlank())
            throw new IllegalStateException("A variável GEMINI_KEY não está configurada no arquivo .env.");

        GeminiRequestVO request = GeminiRequestVO.of(
                "user",
                lyrics.content(),
                0,
                MediaType.APPLICATION_JSON_VALUE,
                SYSTEM_INSTRUCTION
        );

        GeminiResponseVO response = restClient.post()
                .uri(properties.url())
                .header("x-goog-api-key", properties.apiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(GeminiResponseVO.class);

        if (response == null)
            throw new IllegalStateException("Resposta nula recebida da API do Gemini.");

        return new LyricsAnalysis(response.firstText());
    }
}
