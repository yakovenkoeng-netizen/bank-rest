package com.example.bankcards.controller;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.service.CardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public ResponseEntity<Page<CardDTO>> getUserCards(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String status,
            Pageable pageable) {

        Page<CardDTO> cards = cardService.getUserCards(
                userDetails.getUsername(),
                status,
                pageable);
        return ResponseEntity.ok(cards);
    }

    @PostMapping("/{cardId}/block")
    public ResponseEntity<?> blockCard(
            @PathVariable Long cardId,
            @AuthenticationPrincipal UserDetails userDetails) {

        cardService.blockCard(cardId, userDetails.getUsername());
        return ResponseEntity.ok("Card blocked successfully");
    }
}