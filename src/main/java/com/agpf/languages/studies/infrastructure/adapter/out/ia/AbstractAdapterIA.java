package com.agpf.languages.studies.infrastructure.adapter.out.ia;

import java.time.Duration;

public abstract class AbstractAdapterIA {

    protected static final String SYSTEM_INSTRUCTION = """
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

    protected static final String TRANSLATE_INSTRUCTION = """
            Você é um tradutor especializado em inglês e português do Brasil.
            Traduza o trecho ou palavra fornecido para o português do Brasil de forma natural e direta, sem explicações extras.

            Responda exclusivamente em JSON válido seguindo exatamente esta estrutura:
            {
              "traducao": "tradução natural do trecho ou palavra"
            }
            """;

    protected static String sanitizeForLog(String value) {
        return value == null ? "" : value.replaceAll("[\\r\\n]", " ");
    }

    protected static String formatElapsed(Duration duration) {
        long totalSeconds = duration.toSeconds();
        if (totalSeconds >= 60)
            return String.format("%dm %ds", totalSeconds / 60, totalSeconds % 60);

        return String.format("%d ms", duration.toMillis());
    }

}
