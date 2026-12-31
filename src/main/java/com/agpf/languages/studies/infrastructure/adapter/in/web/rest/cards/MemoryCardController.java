package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.cards;

import com.agpf.languages.studies.application.output.cards.OutputMemoryCard;
import com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards.MemoryCardRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/memory-card")
public class MemoryCardController {

    private final MemoryCardService memoryCardService;

    @PostMapping
    public ResponseEntity<String> addMemoryCard(@RequestBody MemoryCardRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        return ResponseEntity.ok().body(memoryCardService.addMemoryCard(request.toCommand()));
    }

    @GetMapping(value = "/cards")
    public ResponseEntity<List<OutputMemoryCard>> getMemoryCards(@RequestParam int pageSize, @RequestParam int currentPage) {
        return ResponseEntity.ok().body(memoryCardService.getMemoryCards(pageSize, currentPage));
    }

}
