package com.example.bankcards.mappers;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.entity.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "fromCardId", source = "fromCard.id")
    @Mapping(target = "toCardId", source = "toCard.id")
    @Mapping(target = "fromCardMaskedNumber", expression = "java(com.example.bankcards.dto.CardResponse.maskCardNumber(tx.getFromCard().getCardNumber()))")
    @Mapping(target = "toCardMaskedNumber", expression = "java(com.example.bankcards.dto.CardResponse.maskCardNumber(tx.getToCard().getCardNumber()))")
    TransactionResponse toResponse(Transaction tx);
}



