package com.example.bankcards.service;


import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.ResourceNotFoundException;
import com.example.bankcards.mappers.CardMapper;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.EncryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository bankCardRepository;
    private final UserRepository userRepository;
    private final EncryptionService encryptionService;
    private final MessageSource messageSource;
    private final CardMapper cardMapper;

    @Transactional
    public CardResponse createCard(CardCreateRequest request) {
        User user = getUserForCardCreation(request);

        if (bankCardRepository.existsByCardNumber(request.getCardNumber())) {
            throw new IllegalArgumentException(messageSource.getMessage("error.card.exists", null, LocaleContextHolder.getLocale()));
        }

        Card card = cardMapper.toEntity(request);
        card.setEncryptedCardNumber(encryptionService.encrypt(request.getCardNumber()));
        card.setStatus(CardStatus.ACTIVE);
        card.setUser(user);

        card.updateStatus();

        Card savedCard = bankCardRepository.save(card);
        return cardMapper.toResponse(savedCard);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getUserCards(UUID userId, Pageable pageable) {
        Page<Card> cards = bankCardRepository.findByUserId(userId, pageable);
        return cards.map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(Pageable pageable) {
        Page<Card> cards = bankCardRepository.findAll(pageable);
        return cards.map(cardMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public CardResponse getCardById(UUID cardId) {
        Card card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("error.card.notFound", new Object[]{cardId}, LocaleContextHolder.getLocale())
                ));
        return cardMapper.toResponse(card);
    }

    @Transactional
    public CardResponse blockCard(UUID cardId) {
        Card card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + cardId));

        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new IllegalStateException(messageSource.getMessage("error.card.expired", null, LocaleContextHolder.getLocale()));
        }

        card.setStatus(CardStatus.BLOCKED);
        Card updatedCard = bankCardRepository.save(card);
        return cardMapper.toResponse(updatedCard);
    }

    @Transactional
    public CardResponse activateCard(UUID cardId) {
        Card card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("error.card.notFound", new Object[]{cardId}, LocaleContextHolder.getLocale())
                ));

        if (card.isExpired()) {
            throw new IllegalStateException(messageSource.getMessage("error.card.expired", null, LocaleContextHolder.getLocale()));
        }

        card.setStatus(CardStatus.ACTIVE);
        Card updatedCard = bankCardRepository.save(card);
        return cardMapper.toResponse(updatedCard);
    }

    @Transactional
    public void deleteCard(UUID cardId) {
        Card card = bankCardRepository.findById(cardId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        messageSource.getMessage("error.card.notFound", new Object[]{cardId}, LocaleContextHolder.getLocale())
                ));
        bankCardRepository.delete(card);
    }

    public boolean isCardOwner(UUID cardId, UUID userId) {
        return bankCardRepository.findByIdAndUserId(cardId, userId).isPresent();
    }

    private User getUserForCardCreation(CardCreateRequest request) {
        if (request.getUserId() != null) {
            return userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            messageSource.getMessage("error.user.notFound", new Object[]{request.getUserId()}, LocaleContextHolder.getLocale())
                    ));
        }
        throw new IllegalArgumentException("User ID is required for card creation");
    }
}