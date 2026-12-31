package com.agpf.languages.studies.domain.port.out.repositories.lyrics;

import com.agpf.languages.studies.domain.model.lyrics.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.lyrics.ProcessedLyrics;

import java.util.Optional;

public interface ProcessedLyricsRepository {

    ProcessedLyrics save(ProcessedLyrics processedLyrics);

    Optional<ProcessedLyrics> findByLyricsHash(String lyricsHash);

    Optional<LyricsAnalysis> findBySongName(String songName);
}
