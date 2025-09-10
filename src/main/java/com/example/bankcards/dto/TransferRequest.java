package com.example.bankcards.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
public class TransferRequest {

    @NotNull(message = "From card ID is required")
    private UUID fromCardId;

    @NotNull(message = "To card ID is required")
    private UUID toCardId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @DecimalMax(value = "1000000", message = "Amount must be less than 1,000,000")
    private BigDecimal amount;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;
}
