package com.example.bankcards.controller;

import com.example.bankcards.dto.CreateCardRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.service.AdminCardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/cards")
public class AdminCardController {

    private final AdminCardService adminCardService;

    public AdminCardController(AdminCardService adminCardService) {
        this.adminCardService = adminCardService;
    }

    @GetMapping
    public ResponseEntity<Page<Card>> getAllCards(Pageable pageable) {
        return ResponseEntity.ok(adminCardService.getAllCards(pageable));
    }

    @PostMapping
    public ResponseEntity<Card> createCard(@RequestBody CreateCardRequest request) {
        Card card = adminCardService.createCard(request);
        return ResponseEntity.ok(card);
    }

    @PutMapping("/{cardId}/activate")
    public ResponseEntity<?> activateCard(@PathVariable Long cardId) {
        adminCardService.activateCard(cardId);
        return ResponseEntity.ok("Card activated");
    }

    @PutMapping("/{cardId}/block")
    public ResponseEntity<?> blockCardByAdmin(@PathVariable Long cardId) {
        adminCardService.blockCardByAdmin(cardId);
        return ResponseEntity.ok("Card blocked");
    }

    @DeleteMapping("/{cardId}")
    public ResponseEntity<?> deleteCard(@PathVariable Long cardId) {
        adminCardService.deleteCard(cardId);
        return ResponseEntity.ok("Card deleted");
    }
}