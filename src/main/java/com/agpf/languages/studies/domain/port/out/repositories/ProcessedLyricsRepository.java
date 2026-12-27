package com.agpf.languages.studies.domain.port.out.repositories;

import com.agpf.languages.studies.domain.model.LyricsAnalysis;
import com.agpf.languages.studies.domain.model.ProcessedLyrics;

import java.util.Optional;

public interface ProcessedLyricsRepository {

    ProcessedLyrics save(ProcessedLyrics processedLyrics);

    Optional<ProcessedLyrics> findByLyricsHash(String lyricsHash);

    Optional<LyricsAnalysis> findBySongName(String songName);
}
