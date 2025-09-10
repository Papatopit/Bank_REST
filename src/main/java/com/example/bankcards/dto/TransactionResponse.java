package com.example.bankcards.dto;

import com.example.bankcards.entity.Transaction;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
public class TransactionResponse {

    private UUID id;
    private UUID fromCardId;
    private String fromCardMaskedNumber;
    private UUID toCardId;
    private String toCardMaskedNumber;
    private BigDecimal amount;
    private Transaction.Status status;
    private String description;
    private LocalDateTime createdAt;
}
