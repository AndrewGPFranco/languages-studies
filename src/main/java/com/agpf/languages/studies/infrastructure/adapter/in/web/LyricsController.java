package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/lyrics")
public class LyricsController {

    private final AnalyzeLyricsUseCase analyzeLyricsUseCase;

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestBody String lyrics) {
        LyricsAnalysis analysis = analyzeLyricsUseCase.execute(new Lyrics(lyrics));
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(analysis.content());
    }
}
