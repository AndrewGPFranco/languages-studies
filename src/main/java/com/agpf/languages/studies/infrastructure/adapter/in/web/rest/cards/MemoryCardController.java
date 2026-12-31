package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.cards;

import com.agpf.languages.studies.domain.port.in.cards.MemoryCardUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/memory-card")
public class MemoryCardController {

    private final MemoryCardUseCase memoryCardUseCase;

}
