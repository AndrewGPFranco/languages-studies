package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.lyrics.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.lyrics.AnalyzeLyricsRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/lyrics")
public class LyricsController {

    private final AnalyzeLyricsUseCase analyzeLyricsUseCase;

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestBody AnalyzeLyricsRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        LyricsAnalysis analysis = analyzeLyricsUseCase.execute(request.toCommand());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(analysis.content());
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getLyricsBySongNameIfExists(@RequestParam String songName) {
        return analyzeLyricsUseCase.getLyricsBySongNameIfExists(songName)
                .map(analysis -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(analysis.content()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
