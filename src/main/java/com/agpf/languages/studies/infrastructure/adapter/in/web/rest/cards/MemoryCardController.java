package com.agpf.languages.studies.infrastructure.adapter.in.web.rest.cards;

import com.agpf.languages.studies.application.command.cards.MemoryCardAnswerCommand;
import com.agpf.languages.studies.application.output.auth.AuthenticatedUser;
import com.agpf.languages.studies.application.output.cards.MemoryCardOutput;
import com.agpf.languages.studies.application.service.cards.MemoryCardService;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards.MemoryCardAnswerRequest;
import com.agpf.languages.studies.infrastructure.adapter.in.web.dto.cards.MemoryCardRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/memory-card")
public class MemoryCardController {

    private final MemoryCardService memoryCardService;

    @PostMapping
    public ResponseEntity<String> addMemoryCard(@AuthenticationPrincipal AuthenticatedUser currentUser, @RequestBody MemoryCardRequest request) {
        if (request == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        return ResponseEntity.ok().body(memoryCardService.addMemoryCard(request.toCommand(currentUser.id())));
    }

    @GetMapping(value = "/cards")
    public ResponseEntity<List<MemoryCardOutput>> getMemoryCards(@AuthenticationPrincipal AuthenticatedUser currentUser,
                                                                 @RequestParam int pageSize, @RequestParam int currentPage) {
        return ResponseEntity.ok().body(memoryCardService.getMemoryCards(currentUser.id(), pageSize, currentPage));
    }

    @GetMapping(value = "/cards-tests")
    public ResponseEntity<List<MemoryCardOutput>> getMemoryCardsForTest(@AuthenticationPrincipal AuthenticatedUser currentUser, @RequestParam int pageSize) {
        return ResponseEntity.ok().body(memoryCardService.getMemoryCardsForTest(currentUser.id(), pageSize));
    }

    @PutMapping(value = "/cards-tests-answers")
    public ResponseEntity<String> saveTestAnswers(@AuthenticationPrincipal AuthenticatedUser currentUser, @RequestBody List<MemoryCardAnswerRequest> requests) {
        if (requests == null)
            throw new IllegalArgumentException("O corpo da requisição não pode ser nulo.");

        List<MemoryCardAnswerCommand> commands = requests.stream()
                .map(request -> {
                    if (request == null)
                        throw new IllegalArgumentException("Item da lista de respostas não pode ser nulo.");
                    return request.toCommand();
                })
                .toList();

        return ResponseEntity.ok().body(memoryCardService.saveTestAnswers(currentUser.id(), commands));
    }
}
