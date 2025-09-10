package com.example.bankcards.mappers;

import com.example.bankcards.dto.CardCreateRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "encryptedCardNumber", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "balance", source = "initialBalance")
    @Mapping(target = "user", ignore = true)
    Card toEntity(CardCreateRequest request);

    @Mapping(target = "maskedCardNumber", expression = "java(com.example.bankcards.dto.CardResponse.maskCardNumber(card.getCardNumber()))")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userEmail", source = "user.email")
    CardResponse toResponse(Card card);
}



