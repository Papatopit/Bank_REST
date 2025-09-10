package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private org.springframework.context.MessageSource messageSource;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    @DisplayName("transferBetweenOwnCards - from card not found throws")
    void transfer_fromNotFound() {
        TransferRequest req = new TransferRequest();
        req.setFromCardId(UUID.randomUUID());
        req.setToCardId(UUID.randomUUID());
        when(cardRepository.findById(req.getFromCardId())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> transactionService.transferBetweenOwnCards(req));
    }

    @Test
    @DisplayName("transferBetweenOwnCards - insufficient funds throws")
    void transfer_insufficientFunds() {
        TransferRequest req = new TransferRequest();
        req.setFromCardId(UUID.randomUUID());
        req.setToCardId(UUID.randomUUID());
        req.setAmount(BigDecimal.TEN);

        Card from = Card.builder().id(req.getFromCardId()).cardNumber("1111").status(CardStatus.ACTIVE).balance(BigDecimal.ONE).expirationDate(LocalDate.now().plusYears(1)).build();
        Card to = Card.builder().id(req.getToCardId()).cardNumber("2222").status(CardStatus.ACTIVE).balance(BigDecimal.ZERO).expirationDate(LocalDate.now().plusYears(1)).build();

        when(cardRepository.findById(req.getFromCardId())).thenReturn(Optional.of(from));
        when(cardRepository.findById(req.getToCardId())).thenReturn(Optional.of(to));

        assertThrows(InsufficientFundsException.class, () -> transactionService.transferBetweenOwnCards(req));
    }

    @Test
    @DisplayName("transferBetweenOwnCards - success updates balances and saves transaction")
    void transfer_success() {
        TransferRequest req = new TransferRequest();
        req.setFromCardId(UUID.randomUUID());
        req.setToCardId(UUID.randomUUID());
        req.setAmount(new BigDecimal("5"));

        Card from = Card.builder().id(req.getFromCardId()).cardNumber("1111").status(CardStatus.ACTIVE).balance(new BigDecimal("10")).expirationDate(LocalDate.now().plusYears(1)).build();
        Card to = Card.builder().id(req.getToCardId()).cardNumber("2222").status(CardStatus.ACTIVE).balance(new BigDecimal("1")).expirationDate(LocalDate.now().plusYears(1)).build();

        when(cardRepository.findById(req.getFromCardId())).thenReturn(Optional.of(from));
        when(cardRepository.findById(req.getToCardId())).thenReturn(Optional.of(to));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(cardRepository.save(any(Card.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TransactionResponse resp = transactionService.transferBetweenOwnCards(req);

        assertEquals(new BigDecimal("5"), resp.getAmount());
        assertEquals(new BigDecimal("5"), from.getBalance());
        assertEquals(new BigDecimal("6"), to.getBalance());
        verify(transactionRepository, atLeastOnce()).save(any(Transaction.class));
    }
}
