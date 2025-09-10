package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EncryptionService encryptionService;

    @Mock
    private org.springframework.context.MessageSource messageSource;

    @InjectMocks
    private CardService cardService;

    @Test
    @DisplayName("createCard - user not found throws")
    void createCard_userNotFound() {
        CardCreateRequest req = new CardCreateRequest();
        req.setUserId(UUID.randomUUID());
        when(userRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cardService.createCard(req));
    }

    @Test
    @DisplayName("createCard - success returns response")
    void createCard_success() {
        UUID userId = UUID.randomUUID();
        CardCreateRequest req = new CardCreateRequest();
        req.setUserId(userId);
        req.setCardNumber("1234567890123456");
        req.setCardHolder("User");
        req.setInitialBalance(BigDecimal.TEN);
        req.setExpirationDate(LocalDate.now().plusYears(2));

        when(userRepository.findById(eq(userId))).thenReturn(Optional.of(User.builder().id(userId).email("u@b.com").build()));
        when(cardRepository.existsByCardNumber("1234567890123456")).thenReturn(false);
        when(encryptionService.encrypt("1234567890123456")).thenReturn("ENC");
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> {
            Card c = invocation.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });

        CardResponse resp = cardService.createCard(req);
        assertNotNull(resp.getId());
        assertEquals("User", resp.getCardHolder());
    }

    @Test
    @DisplayName("blockCard - sets status BLOCKED")
    void blockCard_success() {
        UUID id = UUID.randomUUID();
        Card card = Card.builder()
                .id(id)
                .status(CardStatus.ACTIVE)
                .user(User.builder().id(UUID.randomUUID()).email("u@b.com").build())
                .build();
        when(cardRepository.findById(id)).thenReturn(Optional.of(card));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CardResponse resp = cardService.blockCard(id);
        assertEquals(CardStatus.BLOCKED, resp.getStatus());
    }

    @Test
    @DisplayName("getCardById - not found throws")
    void getCardById_notFound() {
        UUID id = UUID.randomUUID();
        when(cardRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> cardService.getCardById(id));
    }
}