package com.agpf.languages.studies.rest;

import com.agpf.languages.studies.services.gemini.GeminiService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/lyrics")
public class LyricsController {

    private final GeminiService geminiService;

    public LyricsController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping(value = "/analyze", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> analyze(@RequestBody String lyrics) {
        String analysisJson = geminiService.analyzeLyrics(lyrics);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(analysisJson);
    }
}
