package com.example.bankcards.dto;

import com.example.bankcards.entity.CardStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
public class CardResponse {

    private UUID id;
    private String maskedCardNumber;
    private String cardHolder;
    private LocalDate expirationDate;
    private CardStatus status;
    private BigDecimal balance;
    private UUID userId;
    private String userEmail;

    public static String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16) {
            return "**** **** **** ****";
        }
        return "**** **** **** " + cardNumber.substring(12);
    }
}
