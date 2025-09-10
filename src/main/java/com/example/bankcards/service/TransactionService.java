package com.example.bankcards.service;


import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.exception.InsufficientFundsException;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.mappers.TransactionMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CardRepository CardRepository;
    private final MessageSource messageSource;
    private final TransactionMapper transactionMapper;

    @Transactional
    public TransactionResponse transferBetweenOwnCards(TransferRequest request) {
        Card fromCard = getValidCard(request.getFromCardId(), "from");
        Card toCard = getValidCard(request.getToCardId(), "to");

        validateTransfer(fromCard, toCard, request.getAmount());

        Transaction transaction = createTransaction(fromCard, toCard, request);

        try {
            performTransfer(fromCard, toCard, request.getAmount());
            transaction.setStatus(Transaction.Status.COMPLETED);
        } catch (Exception e) {
            transaction.setStatus(Transaction.Status.FAILED);
            throw e;
        } finally {
            transactionRepository.save(transaction);
        }

        return transactionMapper.toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getUserTransactions(UUID userId, Pageable pageable) {
        Page<Transaction> transactions = transactionRepository.findByUserId(userId, pageable);
        return transactions.map(transactionMapper::toResponse);
    }

    public boolean areCardsOwnedByUser(UUID fromCardId, UUID toCardId, UUID userId) {
        return CardRepository.findByIdAndUserId(fromCardId, userId).isPresent() &&
                CardRepository.findByIdAndUserId(toCardId, userId).isPresent();
    }

    private Card getValidCard(UUID cardId, String cardType) {
        Card card = CardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("error.card.notFound", new Object[]{cardId}, LocaleContextHolder.getLocale())
                ));

        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new IllegalStateException(messageSource.getMessage("error.card.notActive", null, LocaleContextHolder.getLocale()));
        }

        if (card.isExpired()) {
            throw new IllegalStateException(messageSource.getMessage("error.card.expired", null, LocaleContextHolder.getLocale()));
        }

        return card;
    }

    private void validateTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        if (fromCard.getId().equals(toCard.getId())) {
            throw new IllegalArgumentException(messageSource.getMessage("error.validation", null, LocaleContextHolder.getLocale()));
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(messageSource.getMessage("error.validation", null, LocaleContextHolder.getLocale()));
        }
    }

    private Transaction createTransaction(Card fromCard, Card toCard, TransferRequest request) {
        return Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .status(Transaction.Status.PENDING)
                .description(request.getDescription())
                .build();
    }

    private void performTransfer(Card fromCard, Card toCard, BigDecimal amount) {
        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));

        CardRepository.save(fromCard);
        CardRepository.save(toCard);
    }
}