package com.ohhigordev.Investment_API.web.dto;

import java.math.BigDecimal;

public record WalletItemDTO(
        String ticker,
        Integer totalQuantity,
        BigDecimal averagePrice,
        BigDecimal totalInvested
) {}
