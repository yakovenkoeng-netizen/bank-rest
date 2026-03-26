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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransferService transferService;

    private User testUser;
    private Card fromCard;
    private Card toCard;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setEmail("test@test.com");
        testUser.setRole(Role.ROLE_USER);

        fromCard = new Card();
        fromCard.setId(1L);
        fromCard.setUser(testUser);
        fromCard.setStatus(StatusCard.ACTIVE);
        fromCard.setBalance(BigDecimal.valueOf(1000));

        toCard = new Card();
        toCard.setId(2L);
        toCard.setUser(testUser);
        toCard.setStatus(StatusCard.ACTIVE);
        toCard.setBalance(BigDecimal.valueOf(500));
    }

    @Test
    void transfer_Success() {
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        assertDoesNotThrow(() -> transferService.transferBetweenOwnCards("test@test.com", 1L, 2L, BigDecimal.valueOf(200)));

        assertEquals(BigDecimal.valueOf(800), fromCard.getBalance());
        assertEquals(BigDecimal.valueOf(700), toCard.getBalance());
        verify(cardRepository, times(2)).save(any(Card.class));
    }

    @Test
    void transfer_NegativeAmount_ThrowsException() {
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transferBetweenOwnCards("test@test.com", 1L, 2L, BigDecimal.valueOf(-100)));

        assertEquals("Amount must be positive", exception.getMessage());
    }

    @Test
    void transfer_InsufficientFunds_ThrowsException() {
        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(testUser));
        when(cardRepository.findById(1L)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2L)).thenReturn(Optional.of(toCard));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> transferService.transferBetweenOwnCards("test@test.com", 1L, 2L, BigDecimal.valueOf(2000)));

        assertEquals("Insufficient funds", exception.getMessage());
    }
}