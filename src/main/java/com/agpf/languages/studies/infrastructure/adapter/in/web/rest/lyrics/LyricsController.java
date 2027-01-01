package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.lyrics;

import com.agpf.languages.studies.application.service.lyrics.AnalyzeLyricsService;
import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.lyrics.AnalyzeLyricsRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/lyrics")
public class LyricsController {

    private final AnalyzeLyricsService analyzeLyricsService;

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestBody AnalyzeLyricsRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        LyricsAnalysis analysis = analyzeLyricsService.execute(request.toCommand());
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(analysis.content());
    }

    @GetMapping(value = "/translate-excerpt")
    public ResponseEntity<String> translateExcerpt(@RequestParam String excertpt) {
        return ResponseEntity.ok().body(analyzeLyricsService.translateExcerpt(excertpt));
    }

    @GetMapping(value = "/get-lyrics")
    public ResponseEntity<List<String>> getTranslatedLyrics(@RequestParam int pageSize, @RequestParam int currentPage) {
        return ResponseEntity.ok().body(analyzeLyricsService.getTranslatedLyrics(pageSize, currentPage));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getLyricsBySongNameIfExists(@RequestParam String songName) {
        return analyzeLyricsService.getLyricsBySongNameIfExists(songName)
                .map(analysis -> ResponseEntity.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(analysis.content()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
