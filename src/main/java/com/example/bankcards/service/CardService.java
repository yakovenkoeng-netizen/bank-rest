package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.StatusCard;
import com.example.bankcards.exception.CardNotActiveException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    public CardService(CardRepository cardRepository,
                       UserRepository userRepository,
                       EncryptionService encryptionService) {
        this.cardRepository = cardRepository;
        this.userRepository = userRepository;
        this.encryptionService = encryptionService;
    }

    // Основной метод с фильтром по статусу
    public Page<CardDTO> getUserCards(String email, String status, Pageable pageable) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Page<Card> cards;

        if (status != null && !status.isEmpty()) {
            try {
                StatusCard statusCard = StatusCard.valueOf(status.toUpperCase());
                cards = cardRepository.findByUserAndStatus(user, statusCard, pageable);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status + ". Allowed: ACTIVE, BLOCKED, EXPIRED");
            }
        } else {
            cards = cardRepository.findByUser(user, pageable);
        }

        return cards.map(this::toDTO);
    }

    @Transactional
    public void blockCard(Long cardId, String email) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card not found"));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!card.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You can only block your own cards");
        }

        if (card.getStatus() != StatusCard.ACTIVE) {
            throw new CardNotActiveException("Only active cards can be blocked");
        }

        card.setStatus(StatusCard.BLOCKED);
        cardRepository.save(card);
    }

    private CardDTO toDTO(Card card) {
        CardDTO dto = new CardDTO();
        dto.setId(card.getId());
        String decryptedNumber = encryptionService.decrypt(card.getNumberCard());
        dto.setNumberCard(encryptionService.maskCardNumber(decryptedNumber));
        dto.setBalance(card.getBalance());
        dto.setExpiryMonth(card.getExpiryMonth());
        dto.setExpiryYear(card.getExpiryYear());
        dto.setStatus(card.getStatus());
        return dto;
    }
}