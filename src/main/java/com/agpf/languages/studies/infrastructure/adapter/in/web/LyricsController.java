package com.agpf.languages.studies.infrastructure.adapter.in.web;

import com.agpf.languages.studies.domain.model.Lyrics;
import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.port.in.AnalyzeLyricsUseCase;
import com.agpf.languages.studies.infrastructure.adapter.in.dtos.InputLyricsAnalysisDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/lyrics")
public class LyricsController {

    private final AnalyzeLyricsUseCase analyzeLyricsUseCase;

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestBody InputLyricsAnalysisDTO input) {
        LyricsAnalysis analysis = analyzeLyricsUseCase.execute(input);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(analysis.content());
    }

    @GetMapping(value = "/{songName}")
    public ResponseEntity<Optional<String>> getLyricsBySongNameIfExists(@PathVariable String songName) {
        Optional<String> lyrics = analyzeLyricsUseCase.getLyricsBySongNameIfExists(songName);
        return ResponseEntity.ok().body(lyrics);
    }
}
