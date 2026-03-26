package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.Role;
import com.example.bankcards.enums.StatusCard;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CardService cardService;

    private User testUser;
    private Card testCard;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@test.com");
        testUser.setRole(Role.ROLE_USER);

        testCard = new Card();
        testCard.setId(1L);
        testCard.setUser(testUser);
        testCard.setStatus(StatusCard.ACTIVE);
        testCard.setBalance(BigDecimal.valueOf(1000));
    }

    @Test
    void blockCard_Success() {
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);

        assertDoesNotThrow(() -> cardService.blockCard(1L, "test@test.com"));

        assertEquals(StatusCard.BLOCKED, testCard.getStatus());
        verify(cardRepository, times(1)).save(testCard);
    }

    @Test
    void blockCard_CardNotFound_ThrowsException() {
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.blockCard(1L, "test@test.com"));

        assertEquals("Card not found", exception.getMessage());
    }

    @Test
    void blockCard_NotOwnCard_ThrowsException() {
        User anotherUser = new User();
        anotherUser.setId(2L);
        testCard.setUser(anotherUser);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.blockCard(1L, "test@test.com"));

        assertEquals("You can only block your own cards", exception.getMessage());
    }

    @Test
    void blockCard_AlreadyBlocked_ThrowsException() {
        testCard.setStatus(StatusCard.BLOCKED);

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> cardService.blockCard(1L, "test@test.com"));

        assertEquals("Only active cards can be blocked", exception.getMessage());
    }
}