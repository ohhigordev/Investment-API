package com.ohhigordev.Investment_API.web.dto;

import com.ohhigordev.Investment_API.domain.enums.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionRequest(
        @NotBlank String ticker,
        @NotNull TransactionType type,
        @Positive Integer quantity,
        @Positive BigDecimal price,
        @NotNull LocalDateTime transactionDate
)
{}
